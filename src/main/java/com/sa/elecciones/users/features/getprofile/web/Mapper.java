package com.sa.elecciones.users.features.getprofile.web;

import com.sa.elecciones.users.features.getprofile.application.GetProfileQuery;
import com.sa.elecciones.users.features.getprofile.application.ProfileResult;

final class Mapper {
   private Mapper() {
   }
   
   public static GetProfileDto.GetProfileResponse toResponse(ProfileResult profileResult) {
      return new GetProfileDto.GetProfileResponse(
         profileResult.userId(),
         profileResult.cui(),
         profileResult.name(),
         profileResult.lastName(),
         profileResult.email()
      );
   }

   public static GetProfileQuery toQuery(GetProfileDto.GetProfileRequest request) {
      return new GetProfileQuery(request.userId());
   }
}
