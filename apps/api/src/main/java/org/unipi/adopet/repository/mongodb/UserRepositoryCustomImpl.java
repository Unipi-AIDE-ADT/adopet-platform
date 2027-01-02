package org.unipi.adopet.repository.mongodb;

import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.util.StringUtils;
import org.unipi.adopet.dto.request.AdopterFilter;
import org.unipi.adopet.dto.request.TeamFilter;
import org.unipi.adopet.model.User;
import org.unipi.adopet.model.embedded.ShelterSummary;
import org.unipi.adopet.model.enums.Role;

@RequiredArgsConstructor
public class UserRepositoryCustomImpl implements UserRepositoryCustom {

    private final MongoTemplate mongo;

    @Override
    public Page<User> searchTeam(Collection<Role> roles, TeamFilter filter, Pageable pageable) {
        List<Criteria> criteria = new ArrayList<>();
        criteria.add(Criteria.where("role").in(roles));
        if (StringUtils.hasText(filter.shelterId())) {
            criteria.add(Criteria.where("shelter._id").is(filter.shelterId()));
        }
        addSearch(criteria, filter.q());
        return page(criteria, pageable);
    }

    @Override
    public Page<User> searchAdopters(AdopterFilter filter, Pageable pageable) {
        List<Criteria> criteria = new ArrayList<>();
        criteria.add(Criteria.where("role").is(Role.ADOPTER));
        addSearch(criteria, filter.q());
        if (StringUtils.hasText(filter.city())) {
            criteria.add(Criteria.where("adopterProfile.city").regex(contains(filter.city())));
        }
        if (filter.profileComplete() != null) {
            Criteria profile = Criteria.where("adopterProfile");
            criteria.add(filter.profileComplete() ? profile.ne(null) : profile.is(null));
        }
        if (filter.registeredFrom() != null) {
            criteria.add(Criteria.where("createdAt")
                    .gte(filter.registeredFrom().atStartOfDay(ZoneOffset.UTC).toInstant()));
        }
        if (filter.registeredTo() != null) {
            criteria.add(Criteria.where("createdAt")
                    .lt(filter.registeredTo().plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant()));
        }
        return page(criteria, pageable);
    }

    @Override
    public Optional<User> changeRole(String userId, Collection<Role> currentRoles, Role role, @Nullable ShelterSummary shelter) {
        Update update = new Update().set("role", role);
        if (shelter == null) {
            update.unset("shelter");
        } else {
            update.set("shelter", shelter);
        }
        Query account = Query.query(Criteria.where("_id").is(userId).and("role").in(currentRoles));
        return Optional.ofNullable(
                mongo.findAndModify(account, update, FindAndModifyOptions.options().returnNew(true), User.class));
    }

    private Page<User> page(List<Criteria> criteria, Pageable pageable) {
        Query query = Query.query(new Criteria().andOperator(criteria));
        long total = mongo.count(query, User.class);
        query.with(pageable).fields().exclude("passwordHash", "favorites");
        return new PageImpl<>(mongo.find(query, User.class), pageable, total);
    }

    private static void addSearch(List<Criteria> criteria, String q) {
        if (StringUtils.hasText(q)) {
            criteria.add(new Criteria().orOperator(
                    Criteria.where("name").regex(contains(q)),
                    Criteria.where("email").regex(contains(q))));
        }
    }

    /** "Contains", ignoring upper and lower case. quote() makes characters such as "." match only themselves. */
    private static Pattern contains(String text) {
        return Pattern.compile(Pattern.quote(text.trim()), Pattern.CASE_INSENSITIVE);
    }
}
