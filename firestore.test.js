const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

test("Unauthenticated user: cannot read or write user profiles", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
});

test("Authenticated user: can create and read their own profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "علي العراقي",
      email: "ali@example.com",
      vaultDocCount: 2,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
});

test("Authenticated user: cannot read another user's profile or vault records", async () => {
  const now = new Date();
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      createdAt: now,
      updatedAt: now,
    });
    await context.firestore().collection("users").doc(BOB_UID).collection("vault_records").doc("rec_1").set({
      userId: BOB_UID,
      memberName: "الأب",
      docSpecId: "national_id",
      docTitle: "البطاقة الوطنية الموحدة",
      categoryName: "IDS",
      widthMm: 85,
      heightMm: 55,
      twoSided: true,
      createdAt: now,
      updatedAt: now,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("vault_records").doc("rec_1").get());
});

test("Authenticated user: can create and query their own vault_records", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("vault_records").doc("rec_10").set({
      userId: ALICE_UID,
      memberName: "مستمسكاتي الشخصية",
      docSpecId: "national_id",
      docTitle: "البطاقة الوطنية الموحدة",
      categoryName: "IDS",
      widthMm: 85,
      heightMm: 55,
      twoSided: true,
      notes: "نسخة أصلية",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("vault_records")
      .where("userId", "==", ALICE_UID)
      .get()
  );
});

test("Authenticated user: can create and query their own ai_generations", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("ai_generations").doc("gen_1").set({
      userId: ALICE_UID,
      prompt: "بدلة رسمية كحلية وخلفية بيضاء",
      mode: "edit",
      modelName: "gemini-nano-banana-2.1",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("ai_generations")
      .where("userId", "==", ALICE_UID)
      .get()
  );
});

test("Shadow update test: rejects ghost fields on profile creation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date();
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "علي",
      isAdminGhost: true,
      createdAt: now,
      updatedAt: now,
    })
  );
});
