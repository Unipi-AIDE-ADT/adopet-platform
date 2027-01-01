// Run with: mongosh "mongodb://USERNAME:PASSWORD@localhost:27017/adopet?authSource=admin&replicaSet=rs0" --file db/mongodb/analytics.js
//or if using docker use these:
// docker exec -i CONTAINER_NAME mongosh "mongodb://USERNAME:PASSWORD@localhost:27017/adopet?authSource=admin&replicaSet=rs0" < db/mongodb/analytics.js
const shelterId = "S017";
const since = new Date(Date.UTC(new Date().getUTCFullYear() - 1, new Date().getUTCMonth(), 1));

// AL-93 - adoptions per month by species
printjson(db.animals.aggregate([
    { $match: { "shelter._id": shelterId, "stays.outcomeType": "Adoption" } },
    { $unwind: "$stays" },
    { $match: { "stays.outcomeType": "Adoption", "stays.outcomeDate": { $gte: since } } },
    { $group: {
            _id: { month: { $dateToString: { format: "%Y-%m", date: "$stays.outcomeDate" } }, species: "$species" },
            adoptions: { $sum: 1 } } },
    { $sort: { "_id.month": 1, "_id.species": 1 } },
    { $project: { _id: 0, month: "$_id.month", species: "$_id.species", adoptions: 1 } }
]).toArray());


// AL-94 - average length of stay by species and size (finished stays)
printjson(db.animals.aggregate([
    { $match: { "shelter._id": shelterId } },
    { $unwind: "$stays" },
    { $match: { "stays.outcomeDate": { $ne: null } } },
    { $set: { days: { $divide: [{ $subtract: ["$stays.outcomeDate", "$stays.intakeDate"] }, 86400000] } } },
    { $group: { _id: { species: "$species", size: "$size" }, averageDays: { $avg: "$days" }, stays: { $sum: 1 } } },
    { $sort: { averageDays: -1 } },
    { $project: { _id: 0, species: "$_id.species", size: "$_id.size",
                  averageDays: { $round: ["$averageDays", 1] }, stays: 1 } }
  ]).toArray());