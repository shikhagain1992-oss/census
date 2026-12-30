const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function ebPayload(userId, override = {}) {
  return {
    userId,
    ebNumber: "0012",
    subEbNumber: "00",
    fullCode: "20-19-001-0012",
    stateName: "পশ্চিমবঙ্গ",
    districtName: "কলকাতা",
    isMarkedComplete: false,
    updatedAt: new Date(Date.now() - 1000),
    ...override,
  };
}

function hhPayload(userId, override = {}) {
  return {
    userId,
    buildingNumber: "001",
    censusHouseNumber: "001",
    householdNumber: "001",
    presentUse: "বাসগৃহ",
    householdTypeCode: "1",
    currentMemberCount: 3,
    status: "SYNCED",
    seId: "",
    updatedAt: new Date(Date.now() - 1000),
    ...override,
  };
}

function memberPayload(userId, override = {}) {
  return {
    userId,
    serialNumber: 1,
    q1Name: "নমুনা সদস্য",
    q2RelationshipCode: "01",
    q3GenderCode: "1",
    q4bAge: "35",
    q5MaritalStatusCode: "2",
    isComplete: true,
    isDeletedInRevisional: false,
    updatedAt: new Date(Date.now() - 1000),
    ...override,
  };
}

test("Unauthenticated users cannot read or write training data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("training_users").doc(ALICE_UID).collection("enumeration_blocks").get()
  );
  await assertFails(
    unauthDb.collection("training_users").doc(ALICE_UID).collection("enumeration_blocks").doc("eb_1").set(ebPayload(ALICE_UID))
  );
});

test("Owner can create, update, list, and delete EB, household, and member", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ebRef = db.collection("training_users").doc(ALICE_UID).collection("enumeration_blocks").doc("eb_1");
  const hhRef = ebRef.collection("households").doc("hh_1");
  const memRef = hhRef.collection("members").doc("mem_1");

  await assertSucceeds(ebRef.set(ebPayload(ALICE_UID)));
  await assertSucceeds(ebRef.update({ isMarkedComplete: true, updatedAt: new Date(Date.now() - 500) }));
  await assertSucceeds(hhRef.set(hhPayload(ALICE_UID)));
  await assertSucceeds(memRef.set(memberPayload(ALICE_UID)));
  await assertSucceeds(ebRef.collection("households").get());
  await assertSucceeds(hhRef.collection("members").get());
  await assertSucceeds(memRef.delete());
});

test("Cross-user access and spoofed userId are denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("training_users").doc(ALICE_UID).collection("enumeration_blocks").doc("eb_1").set(ebPayload(ALICE_UID))
  );
  await assertFails(
    bobDb.collection("training_users").doc(ALICE_UID).collection("enumeration_blocks").doc("eb_1").get()
  );
  await assertFails(
    bobDb.collection("training_users").doc(ALICE_UID).collection("enumeration_blocks").get()
  );
  await assertFails(
    aliceDb.collection("training_users").doc(ALICE_UID).collection("enumeration_blocks").doc("eb_2").set(ebPayload(BOB_UID))
  );
});

test("Ghost fields, invalid status enum, and future timestamps are rejected", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ebRef = db.collection("training_users").doc(ALICE_UID).collection("enumeration_blocks").doc("eb_1");

  await assertFails(ebRef.set(ebPayload(ALICE_UID, { extraAdminField: true })));
  await assertFails(ebRef.set(ebPayload(ALICE_UID, { updatedAt: new Date(Date.now() + 60000) })));
  await assertFails(ebRef.collection("households").doc("hh_bad").set(hhPayload(ALICE_UID, { status: "HACKED" })));
});
