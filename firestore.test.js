const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_1";
const BOB_UID = "bob_student_2";
const ADMIN_UID = "ramji_admin_1";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, email = "alice@gmail.com") {
  const now = new Date(Date.now() - 5000);
  return {
    userId: uid,
    firstName: "Aarav",
    lastName: "Sharma",
    studentClass: "Class 9",
    section: "Agni",
    phoneNumber: "9876543210",
    phoneVerified: true,
    googleEmail: email,
    studyPin: "study2026",
    acceptedTerms: true,
    createdAt: now,
    updatedAt: now,
  };
}

function validMaterial(uid) {
  const now = new Date(Date.now() - 5000);
  return {
    userId: uid,
    materialType: "NOTES",
    subjectCode: "041",
    subjectName: "Mathematics",
    chapterTitle: "Ch. 01: The World of Numbers",
    subtitle: "Complete Chapter Notes & Examples",
    content: "Real numbers include rational and irrational numbers...",
    createdAt: now,
    updatedAt: now,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write profiles or materials", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID))
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("savedMaterials")
      .get()
  );
});

test("Authenticated student can create, read, and partially update own profile", async () => {
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@gmail.com", email_verified: true })
    .firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      section: "Sky",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid section enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      section: "InvalidSection",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Shadow update & identity spoofing rejected on StudentProfile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validProfile(ALICE_UID),
      isAdmin: true,
    })
  );

  // @DocumentId 'id' key rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validProfile(ALICE_UID),
      id: ALICE_UID,
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validProfile(ALICE_UID),
      createdAt: new Date(Date.now() + 60000),
    })
  );

  // Cannot create profile under another UID
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set(validProfile(BOB_UID))
  );
});

test("Cross-user PII access and unverified admin email spoofing rejected", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(BOB_UID).set(validProfile(BOB_UID, "bob@gmail.com"));
  });

  // Regular user cannot read Bob's profile or list users
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@gmail.com", email_verified: true })
    .firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").get());

  // Unverified spoofed admin email cannot list users
  const spoofedDb = testEnv
    .authenticatedContext("spoof_uid", { email: "jir262184@gmail.com", email_verified: false })
    .firestore();
  await assertFails(spoofedDb.collection("users").get());

  // Verified bootstrapped admin email CAN list and read profiles
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: "jir262184@gmail.com", email_verified: true })
    .firestore();
  await assertSucceeds(adminDb.collection("users").get());
  await assertSucceeds(adminDb.collection("users").doc(BOB_UID).get());
});

test("Owner can CRUD savedMaterials subcollection; other users blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const matRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("savedMaterials")
    .doc("mat_01");

  await assertSucceeds(matRef.set(validMaterial(ALICE_UID)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedMaterials").get()
  );
  await assertSucceeds(
    matRef.update({
      content: "Updated notes content",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user access blocked
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("savedMaterials").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("savedMaterials")
      .doc("mat_01")
      .get()
  );

  await assertSucceeds(matRef.delete());
});
