const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_pro_123";
const BOB_UID = "bob_pro_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validAthletePayload(uid, createdAt = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    name: "Lorenzo Bianchi",
    tournamentContext: "ATP Challenger Terra Rossa",
    weightKg: 74.5,
    heightCm: 183,
    bodyFatPct: 8.5,
    neatKcal: 500,
    ambientTempC: 27,
    playingStyle: "AGGRESSIVE_BASELINER",
    courtSurface: "RED_CLAY",
    sweatProfile: "SALTY",
    giSensitivity: "MODERATE",
    matchHour: 15,
    matchMinute: 30,
    sleepHour: 23,
    sleepMinute: 0,
    trainingLoad: "MATCH_DAY",
    language: "IT",
    delayMinutes: 0,
    checkedMealIds: [],
    swappedMealIds: [],
    checkedSupplementIds: [],
    createdAt,
    updatedAt: createdAt,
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

test("Unauthenticated user cannot read, list, or write athlete profiles", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validAthletePayload(ALICE_UID))
  );
});

test("Authenticated user can create, get, partially update, and delete own profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(ref.set(validAthletePayload(ALICE_UID)));
  await assertSucceeds(ref.get());

  await assertSucceeds(
    ref.update({
      weightKg: 75.0,
      delayMinutes: 45,
      checkedMealIds: ["match_t4h"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Listing users collection is strictly forbidden (PII isolation)
  await assertFails(aliceDb.collection("users").get());

  await assertSucceeds(ref.delete());
});

test("Cross-user access is strictly denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(BOB_UID).set(validAthletePayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      weightKg: 80.0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(aliceDb.collection("users").doc(BOB_UID).delete());
});

test("Red team: rejects ghost fields, immutable createdAt/userId tampering, invalid enums, and future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb.collection("users").doc(ALICE_UID);
  await assertSucceeds(ref.set(validAthletePayload(ALICE_UID)));

  // Ghost field injection
  await assertFails(
    aliceDb.collection("users").doc("ghost_doc").set({
      ...validAthletePayload(ALICE_UID),
      isAdmin: true,
    })
  );

  // Immutable createdAt mutation
  await assertFails(
    ref.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Invalid enum value
  await assertFails(
    ref.update({
      courtSurface: "MARS_DUST",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Out-of-bounds weight
  await assertFails(
    ref.update({
      weightKg: 999.0,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp spoofing
  await assertFails(
    ref.update({
      weightKg: 76.0,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});
