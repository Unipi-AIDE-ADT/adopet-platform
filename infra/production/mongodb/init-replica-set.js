// Initiates rs0 (primary, secondary1, secondary2) and creates the root and API users. Safe to run again.
// Run on MONGO_PRIMARY_HOST: ./compose.sh exec mongo mongosh --quiet /scripts/init-replica-set.js

const env = process.env;
for (const name of ["MONGO_PRIMARY_HOST", "MONGO_ROOT_USERNAME", "MONGO_ROOT_PASSWORD", "MONGO_APP_PASSWORD"]) {
  if (!env[name]) {
    throw new Error(`${name} is not set`);
  }
}
const members = [
  { role: "primary", host: env.MONGO_PRIMARY_HOST, priority: 3 },
  { role: "secondary1", host: env.MONGO_SECONDARY1_HOST, priority: 2 },
  { role: "secondary2", host: env.MONGO_SECONDARY2_HOST, priority: 1 },
].filter((m) => m.host);
if (members.length === 2) {
  throw new Error("Set both MONGO_SECONDARY1_HOST and MONGO_SECONDARY2_HOST, or neither.");
}
const admin = db.getSiblingDB("admin");

let signedIn = false;
try {
  admin.auth(env.MONGO_ROOT_USERNAME, env.MONGO_ROOT_PASSWORD);
  signedIn = true;
} catch (e) {
  print("No root user yet: using the localhost exception");
}

try {
  rs.status();
  print("Replica set already initiated");
} catch (e) {
  if (e.codeName !== "NotYetInitialized") {
    throw e;
  }
  rs.initiate({
    _id: "rs0",
    members: members.map((m, i) => ({ _id: i, host: `${m.host}:27017`, priority: m.priority, tags: { role: m.role } })),
  });
  print("Replica set initiated: " + members.map((m) => `${m.role}=${m.host}`).join(", "));
}

for (let i = 0; i < 60 && !db.hello().isWritablePrimary; i++) {
  sleep(1000);
}
if (!db.hello().isWritablePrimary) {
  throw new Error("This member is not primary. Run the script on MONGO_PRIMARY_HOST.");
}

function createUser(database, user) {
  try {
    db.getSiblingDB(database).createUser(user);
    print(`Created user ${user.user} in ${database}`);
  } catch (e) {
    if (e.code === 51003) {
      print(`User ${user.user} already exists in ${database}`);
    } else {
      throw e;
    }
  }
}

if (!signedIn) {
  createUser("admin", { user: env.MONGO_ROOT_USERNAME, pwd: env.MONGO_ROOT_PASSWORD, roles: ["root"] });
  admin.auth(env.MONGO_ROOT_USERNAME, env.MONGO_ROOT_PASSWORD);
}
createUser("adopet", { user: "adopet", pwd: env.MONGO_APP_PASSWORD, roles: [{ role: "readWrite", db: "adopet" }] });

const roles = Object.fromEntries(rs.conf().members.map((m) => [m.host, m.tags.role]));
printjson(rs.status().members.map((m) => ({ role: roles[m.name], host: m.name, state: m.stateStr })));
