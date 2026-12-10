const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_noorfit_123";
const BOB_UID = "bob_noorfit_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, ts) {
  return {
    userId: uid,
    displayName: "Ahmad Fauzi",
    gender: "MALE",
    age: 28,
    heightCm: 172.0,
    weightKg: 68.5,
    neckCm: 37.5,
    waistCm: 80.0,
    hipCm: 94.0,
    activityLevel: "MODERATE",
    fitnessGoal: "MAINTENANCE",
    cityName: "Jakarta",
    latitude: -6.2088,
    longitude: 106.8456,
    dailyWaterTargetMl: 2500,
    fastingActive: false,
    fastingType: "NONE",
    remindersEnabled: true,
    transitionStyle: "SPRING_FLOW",
    createdAt: ts,
    updatedAt: ts,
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

test("Unauthenticated access is denied across all user collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, ts)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("hydrationLogs").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("dailyLogs").doc("2026-12-09").get());
});

test("Owner can create and partially update UserHealthProfile; ghost fields & cross-user access rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Create valid profile (no @DocumentId `id` field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );

  // Partial update fasting mode & transition style
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fastingActive: true,
      fastingType: "SENIN_KAMIS",
      transitionStyle: "LUMINOUS_FADE",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field (shadow update)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({
    displayName: "Hijacked",
    updatedAt: new Date(Date.now() - 500),
  }));
});

test("Hydration logs: owner CRUD and filtered query succeed; future timestamp & extra @DocumentId id fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  // Create log with optional note omitted
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("hydrationLogs").doc("log_1").set({
      userId: ALICE_UID,
      dateKey: "2026-12-09",
      amountMl: 250,
      prayerWindow: "SAHUR",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Query matching Kotlin repository
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("hydrationLogs")
      .where("dateKey", "==", "2026-12-09")
      .get()
  );

  // Reject @DocumentId `id` field inside document payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("hydrationLogs").doc("log_2").set({
      id: "log_2",
      userId: ALICE_UID,
      dateKey: "2026-12-09",
      amountMl: 300,
      prayerWindow: "SUBUH",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject tampered future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("hydrationLogs").doc("log_3").set({
      userId: ALICE_UID,
      dateKey: "2026-12-09",
      amountMl: 250,
      prayerWindow: "DZUHUR",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject cross-user list
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("hydrationLogs").get()
  );
});

test("Metric snapshots and daily logs: valid Kotlin payloads succeed and invalid bounds fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("metricSnapshots").doc("snap_1").set({
      userId: ALICE_UID,
      bmi: 23.1,
      bmr: 1640.5,
      tdee: 2542.8,
      bodyFatPercent: 16.4,
      idealWeightKg: 67.7,
      waistToHeightRatio: 0.46,
      weightKg: 68.5,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Snapshots are immutable
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("metricSnapshots").doc("snap_1").update({
      bmi: 19.0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Daily log create and partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("dailyLogs").doc("2026-12-09").set({
      userId: ALICE_UID,
      dateKey: "2026-12-09",
      fastingType: "AYYAMUL_BIDH",
      fastingCompleted: false,
      completedMeals: ["SAHUR"],
      completedWorkoutIds: [],
      completedSunnahIds: ["sunnah_water"],
      caloriesConsumed: 550,
      workoutMinutes: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("dailyLogs").doc("2026-12-09").update({
      fastingCompleted: true,
      completedMeals: ["SAHUR", "IFTAR"],
      caloriesConsumed: 1200,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject mismatched dateKey document ID vs field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("dailyLogs").doc("2026-12-10").set({
      userId: ALICE_UID,
      dateKey: "2026-12-09",
      fastingType: "NONE",
      fastingCompleted: false,
      completedMeals: [],
      completedWorkoutIds: [],
      completedSunnahIds: [],
      caloriesConsumed: 0,
      workoutMinutes: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});
