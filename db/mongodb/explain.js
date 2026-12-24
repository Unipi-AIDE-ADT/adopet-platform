const adopet = db.getSiblingDB("adopet");

function stages(plan) {
  const names = [plan.stage];
  if (plan.inputStage) names.push(...stages(plan.inputStage));
  (plan.inputStages || []).forEach(p => names.push(...stages(p)));
  return names;
}

function summary(explained) {
  const winning = explained.queryPlanner.winningPlan;
  const plan = winning.queryPlan || winning;
  const s = explained.executionStats;
  return { plan: stages(plan).join(" <- "), returned: s.nReturned, docsExamined: s.totalDocsExamined, ms: s.executionTimeMillis };
}

function measure(label, makeCursor) {
  print("\n" + label);
  printjson({ withIndex: summary(makeCursor().explain("executionStats")),
              collectionScan: summary(makeCursor().hint({ $natural: 1 }).explain("executionStats")) });
}

const shelterId = adopet.shelters.findOne()._id;
const adopterId = adopet.users.findOne({ role: "ADOPTER" })._id;
const email = adopet.users.findOne().email;
const adoptable = { $in: ["AVAILABLE", "RESERVED"] };

measure("Animal list: dogs, medium", () =>
  adopet.animals.find({ status: adoptable, species: "DOG", size: "MEDIUM" }).limit(20));
measure("Animal list: dogs with a trait", () =>
  adopet.animals.find({ status: adoptable, species: "DOG", traits: { $all: ["PLAYFUL"] } }).limit(20));
measure("Animal list: dogs of one breed", () =>
  adopet.animals.find({ status: adoptable, species: "DOG", breed: "Labrador Retriever Mix" }).limit(20));
measure("Shelter's available animals", () =>
  adopet.animals.find({ "shelter._id": shelterId, status: "AVAILABLE" }));
measure("Review queue", () =>
  adopet.applications.find({ "shelter._id": shelterId, status: "PENDING" }).sort({ createdAt: 1 }));
measure("My applications", () =>
  adopet.applications.find({ "adopter._id": adopterId }).sort({ createdAt: -1 }));
measure("Sign-in by email", () =>
  adopet.users.find({ email: email }));