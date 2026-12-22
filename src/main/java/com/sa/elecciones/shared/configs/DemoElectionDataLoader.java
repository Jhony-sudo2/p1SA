package com.sa.elecciones.shared.configs;

import com.sa.elecciones.elections.application.model.UploadedFile;
import com.sa.elecciones.elections.application.port.out.IFileStorage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Perfil demo: deja cargados los datos ficticios minimos del enunciado sin ejecutar nada a mano.
 *
 * <p>Al terminar el arranque (despues de Flyway y de las cuentas iniciales de {@link DataSeeder}),
 * si la eleccion {@value #ELECTION_CODE} no existe, sube a Silo/MinIO los archivos de ejemplo y
 * ejecuta {@code demo/eleccion-datos-minimos.sql} en una sola transaccion. Si algo falla no queda
 * nada a medias y la aplicacion sigue arrancando.
 */
@Component
@Profile("demo")
public class DemoElectionDataLoader {
  static final String ELECTION_CODE = "ELEC-CARGA-2027";
  private static final Logger LOGGER = LoggerFactory.getLogger(DemoElectionDataLoader.class);
  private static final String SCRIPT = "demo/eleccion-datos-minimos.sql";
  private static final Pattern SAFE_FILE_ID = Pattern.compile("[A-Za-z0-9/_-]+\\.[A-Za-z0-9]{1,8}");

  private final JdbcTemplate jdbcTemplate;
  private final TransactionTemplate transactionTemplate;
  private final IFileStorage fileStorage;

  public DemoElectionDataLoader(
      JdbcTemplate jdbcTemplate,
      PlatformTransactionManager transactionManager,
      IFileStorage fileStorage) {
    this.jdbcTemplate = jdbcTemplate;
    this.transactionTemplate = new TransactionTemplate(transactionManager);
    this.fileStorage = fileStorage;
  }

  @EventListener(ApplicationReadyEvent.class)
  public void load() {
    if (count("SELECT count(*) FROM elections.elections WHERE code = ?", ELECTION_CODE) > 0) {
      LOGGER.info("Demo data: election {} is already loaded", ELECTION_CODE);
      return;
    }
    if (count("SELECT count(*) FROM users.users WHERE role = ?", "ADMIN") == 0
        || count("SELECT count(*) FROM users.users WHERE role = ?", "REVIEWER") == 0) {
      LOGGER.warn("Demo data: election {} was not loaded because it needs the initial administrator "
          + "and reviewer accounts (INITIAL_USERS_ENABLED=true)", ELECTION_CODE);
      return;
    }
    try {
      String script = render(readScript(), storeSampleFiles());
      transactionTemplate.executeWithoutResult(status -> jdbcTemplate.execute(
          (ConnectionCallback<Void>) connection -> {
            ScriptUtils.executeSqlScript(
                connection, new ByteArrayResource(script.getBytes(StandardCharsets.UTF_8)));
            return null;
          }));
      LOGGER.info("Demo data: election {} loaded (PUBLICADA, 50 registered voters, 30 ballots)",
          ELECTION_CODE);
    } catch (RuntimeException exception) {
      LOGGER.error("Demo data: election {} could not be loaded; nothing was saved: {}",
          ELECTION_CODE, exception.getMessage());
    }
  }

  private Map<String, String> storeSampleFiles() {
    Map<String, String> files = new LinkedHashMap<>();
    files.put("logo_publico", store("parties/logos", "logo-partido.png", "image/png", true));
    files.put("logo_privado", store("parties/logos", "logo-partido.png", "image/png", false));
    files.put("foto_publica", store("candidacies/photos", "foto-candidatura.png", "image/png", true));
    files.put("foto_privada", store("candidacies/photos", "foto-candidatura.png", "image/png", false));
    files.put("documento", store("parties/documents", "documento-legal.pdf", "application/pdf", false));
    return files;
  }

  private String store(String folder, String fileName, String contentType, boolean publiclyReadable) {
    try {
      byte[] content = new ClassPathResource("demo/archivos/" + fileName).getContentAsByteArray();
      return fileStorage.store(folder, new UploadedFile(fileName, contentType, content), publiclyReadable);
    } catch (IOException | RuntimeException exception) {
      // Los datos se cargan igual; solo la descarga de ese archivo respondera 404.
      LOGGER.warn("Demo data: sample file {} could not be stored: {}", fileName, exception.getMessage());
      return "demo/no-disponible" + fileName.substring(fileName.lastIndexOf('.'));
    }
  }

  static String render(String script, Map<String, String> files) {
    String rendered = script;
    for (Map.Entry<String, String> file : files.entrySet()) {
      if (!SAFE_FILE_ID.matcher(file.getValue()).matches()) {
        throw new IllegalStateException("Unexpected file identifier for " + file.getKey());
      }
      rendered = rendered.replace("${" + file.getKey() + "}", file.getValue());
    }
    return rendered;
  }

  private String readScript() {
    try {
      return new ClassPathResource(SCRIPT).getContentAsString(StandardCharsets.UTF_8);
    } catch (IOException exception) {
      throw new IllegalStateException("Demo data script " + SCRIPT + " is missing", exception);
    }
  }

  private long count(String sql, String argument) {
    Long value = jdbcTemplate.queryForObject(sql, Long.class, argument);
    return value == null ? 0 : value;
  }
}
