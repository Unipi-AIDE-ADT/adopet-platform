package org.unipi.adopet.repository.mongodb;

import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Repository;
import org.unipi.adopet.dto.response.ApprovalRateResponse;
import org.unipi.adopet.dto.response.LengthOfStayResponse;
import org.unipi.adopet.dto.response.MonthlyAdoptionsResponse;
import org.unipi.adopet.dto.response.OutcomeCountResponse;
import org.unipi.adopet.model.enums.ApplicationStatus;

/** The analytics pipelines. shelterId null = the whole platform. */
@Repository
public class AnalyticsRepository {

    private final MongoTemplate mongo;

    public AnalyticsRepository(@Qualifier("analyticsMongoTemplate") MongoTemplate mongo) {
        this.mongo = mongo;
    }

    public List<MonthlyAdoptionsResponse> adoptionsPerMonth(String shelterId, Instant since) {
        Aggregation pipeline = Aggregation.newAggregation(
                Aggregation.match(shelter(shelterId).and("stays.outcomeType").is("Adoption")),
                Aggregation.unwind("stays"),
                Aggregation.match(Criteria.where("stays.outcomeType").is("Adoption").and("stays.outcomeDate").gte(since)),
                Aggregation.stage("""
                        { $group: {
                            _id: { month: { $dateToString: { format: "%Y-%m", date: "$stays.outcomeDate" } }, species: "$species" },
                            adoptions: { $sum: 1 } } }
                        """),
                Aggregation.stage("{ $sort: { '_id.month': 1, '_id.species': 1 } }"),
                Aggregation.stage("{ $project: { _id: 0, month: '$_id.month', species: '$_id.species', adoptions: 1 } }"));
        return mongo.aggregate(pipeline, "animals", MonthlyAdoptionsResponse.class).getMappedResults();
    }

    public List<LengthOfStayResponse> lengthOfStay(String shelterId) {
        Aggregation pipeline = Aggregation.newAggregation(
                Aggregation.match(shelter(shelterId)),
                Aggregation.unwind("stays"),
                Aggregation.match(Criteria.where("stays.outcomeDate").ne(null)),
                Aggregation.stage("""
                        { $set: { days: {
                            $divide: [{ $subtract: ["$stays.outcomeDate", "$stays.intakeDate"] }, 86400000] } } }
                        """),
                Aggregation.stage("""
                        { $group: { _id: { species: "$species", size: "$size" },
                                    averageDays: { $avg: "$days" }, stays: { $sum: 1 } } }
                        """),
                Aggregation.stage("{ $sort: { averageDays: -1 } }"),
                Aggregation.stage("""
                        { $project: { _id: 0, species: "$_id.species", size: "$_id.size",
                                      averageDays: { $round: ["$averageDays", 1] }, stays: 1 } }
                        """));
        return mongo.aggregate(pipeline, "animals", LengthOfStayResponse.class).getMappedResults();
    }

    public List<OutcomeCountResponse> outcomes(String shelterId) {
        Aggregation pipeline = Aggregation.newAggregation(
                Aggregation.match(shelter(shelterId)),
                Aggregation.unwind("stays"),
                Aggregation.match(Criteria.where("stays.outcomeType").ne(null)),
                Aggregation.stage("{ $group: { _id: '$stays.outcomeType', count: { $sum: 1 } } }"),
                Aggregation.stage("{ $sort: { count: -1 } }"),
                Aggregation.stage("{ $project: { _id: 0, outcome: '$_id', count: 1 } }"));
        return mongo.aggregate(pipeline, "animals", OutcomeCountResponse.class).getMappedResults();
    }

    public List<ApprovalRateResponse> approvalRates(String shelterId) {
        Aggregation pipeline = Aggregation.newAggregation(
                Aggregation.match(shelter(shelterId).and("status").in(ApplicationStatus.APPROVED, ApplicationStatus.REJECTED)),
                Aggregation.stage("""
                        { $group: {
                            _id: "$shelter._id",
                            shelterName: { $first: "$shelter.name" },
                            decided: { $sum: 1 },
                            approved: { $sum: { $cond: [{ $eq: ["$status", "APPROVED"] }, 1, 0] } },
                            averageHoursToDecision: { $avg: {
                                $divide: [{ $subtract: ["$decidedAt", "$createdAt"] }, 3600000] } } } }
                        """),
                Aggregation.stage("""
                        { $project: { _id: 0, shelterId: "$_id", shelterName: 1, decided: 1, approved: 1,
                                      approvalRate: { $round: [{ $divide: ["$approved", "$decided"] }, 3] },
                                      averageHoursToDecision: { $round: ["$averageHoursToDecision", 1] } } }
                        """),
                Aggregation.stage("{ $sort: { approvalRate: -1 } }"));
        return mongo.aggregate(pipeline, "applications", ApprovalRateResponse.class).getMappedResults();
    }


    /** Every pipeline starts here: one shelter, or no condition for the platform. */
    static Criteria shelter(String shelterId) {
        return shelterId == null ? new Criteria() : Criteria.where("shelter._id").is(shelterId);
    }
}
