package org.unipi.adopet.mapper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import org.springframework.stereotype.Component;
import org.unipi.adopet.dto.request.ProfileRequest;
import org.unipi.adopet.dto.request.ProfileRequest.HouseholdInput;
import org.unipi.adopet.dto.request.ProfileRequest.HousingInput;
import org.unipi.adopet.dto.request.ProfileRequest.PreferencesInput;
import org.unipi.adopet.model.embedded.AdopterProfile;
import org.unipi.adopet.model.embedded.Household;
import org.unipi.adopet.model.embedded.Housing;
import org.unipi.adopet.model.embedded.Preferences;
import org.unipi.adopet.dto.response.AdopterResponse;
import org.unipi.adopet.dto.response.UserResponse;
import org.unipi.adopet.model.User;

@Component
public class UserMapper {

    public AdopterProfile toProfile(ProfileRequest r) {
        PreferencesInput p = r.preferences();
        return AdopterProfile.builder()
                .city(r.city())
                .housing(Housing.builder()
                        .type(r.housing().type())
                        .areaSqm(r.housing().areaSqm())
                        .hasGarden(r.housing().hasGarden())
                        .isRented(r.housing().isRented())
                        .build())
                .household(Household.builder()
                        .hasChildren(r.household().hasChildren())
                        .otherPets(r.household().otherPets() == null ? new ArrayList<>() : new ArrayList<>(r.household().otherPets()))
                        .build())
                .experience(r.experience())
                .hoursAwayDaily(r.hoursAwayDaily())
                .preferences(p == null ? new Preferences() : Preferences.builder()
                        .species(p.species() == null ? new HashSet<>() : new HashSet<>(p.species()))
                        .sizes(p.sizes() == null ? new HashSet<>() : new HashSet<>(p.sizes()))
                        .minAgeMonths(p.minAgeMonths())
                        .maxAgeMonths(p.maxAgeMonths())
                        .traits(p.traits() == null ? new HashSet<>() : new HashSet<>(p.traits()))
                        .build())
                .build();
    }

    /** The stored profile in the request's shape; null when there is none. Staff screens use it too. */
    public ProfileRequest toProfileInput(AdopterProfile profile) {
        if (profile == null) {
            return null;
        }
        Housing h = profile.getHousing();
        Household hh = profile.getHousehold();
        Preferences p = profile.getPreferences();
        return new ProfileRequest(
                profile.getCity(),
                h == null ? null : new HousingInput(h.getType(), h.getAreaSqm(), h.isHasGarden(), h.isRented()),
                hh == null ? null : new HouseholdInput(hh.isHasChildren(), hh.getOtherPets() == null ? List.of() : hh.getOtherPets()),
                profile.getExperience(),
                profile.getHoursAwayDaily(),
                p == null ? null : new PreferencesInput(p.getSpecies(), p.getSizes(), p.getMinAgeMonths(), p.getMaxAgeMonths(), p.getTraits()));
    }
        public UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getName(), user.getRole(),
                user.getShelter() == null ? null : user.getShelter().getId(),
                user.getShelter() == null ? null : user.getShelter().getName(),
                user.getCreatedAt());
    }

    public AdopterResponse toAdopterResponse(User user) {
        AdopterProfile profile = user.getAdopterProfile();
        return new AdopterResponse(user.getId(), user.getEmail(), user.getName(),
                profile == null ? null : profile.getCity(), profile != null, user.getCreatedAt());
    }

}
