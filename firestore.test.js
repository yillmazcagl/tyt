const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_tyt_123";
const BOB_UID = "bob_tyt_456";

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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("dailyProgress").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("studySessions").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("trialExams").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("smartNotes").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("topicProgress").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("smartNotes").doc("note_1").set({
      userId: ALICE_UID,
      title: "Paragraf Notu",
      subject: "Türkçe",
      content: "Ana düşünce son cümlede aranır.",
      pinned: false,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("DailyProgress: owner CRUD succeeds, cross-user and ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);

  const docRef = aliceDb.collection("users").doc(ALICE_UID).collection("dailyProgress").doc("2026-12-14");
  await assertSucceeds(
    docRef.set({
      userId: ALICE_UID,
      dateKey: "2026-12-14",
      completedTaskIds: ["b1_t1", "b1_t2"],
      completedCount: 2,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    docRef.update({
      completedTaskIds: ["b1_t1", "b1_t2", "b1_t3"],
      completedCount: 3,
      updatedAt: updated,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("dailyProgress").get());

  // Cross-user denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("dailyProgress").doc("2026-12-14").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("dailyProgress").get());

  // Immutable createdAt change denied
  await assertFails(
    docRef.update({
      createdAt: updated,
      updatedAt: updated,
    })
  );

  // Ghost field / @DocumentId id field denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("dailyProgress").doc("2026-12-15").set({
      id: "2026-12-15",
      userId: ALICE_UID,
      dateKey: "2026-12-15",
      completedTaskIds: [],
      completedCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("StudySession: valid create & list succeed, future timestamp & invalid bounds fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("studySessions").doc("sess_1").set({
      userId: ALICE_UID,
      subject: "Matematik",
      durationMinutes: 45,
      durationSeconds: 2700,
      dateKey: "2026-12-14",
      note: "Problem rutini",
      createdAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("studySessions").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("studySessions").get());

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("studySessions").doc("sess_future").set({
      userId: ALICE_UID,
      subject: "Türkçe",
      durationMinutes: 30,
      durationSeconds: 1800,
      dateKey: "2026-12-14",
      createdAt: new Date(Date.now() + 60000),
    })
  );

  // Duration out of bounds rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("studySessions").doc("sess_bad").set({
      userId: ALICE_UID,
      subject: "Türkçe",
      durationMinutes: 0,
      durationSeconds: 0,
      dateKey: "2026-12-14",
      createdAt: now,
    })
  );
});

test("TrialExam: valid TYT exam bounds succeed, impossible question totals fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("trialExams").doc("exam_1").set({
      userId: ALICE_UID,
      title: "3D TYT Deneme 1",
      dateKey: "2026-12-14",
      turkceCorrect: 32,
      turkceWrong: 4,
      matCorrect: 28,
      matWrong: 4,
      sosyalCorrect: 16,
      sosyalWrong: 2,
      fenCorrect: 15,
      fenWrong: 2,
      totalNet: 88.0,
      createdAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("trialExams").get());

  // Sum > 40 rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("trialExams").doc("exam_bad").set({
      userId: ALICE_UID,
      title: "Hatalı Deneme",
      dateKey: "2026-12-14",
      turkceCorrect: 35,
      turkceWrong: 10,
      matCorrect: 20,
      matWrong: 0,
      sosyalCorrect: 10,
      sosyalWrong: 0,
      fenCorrect: 10,
      fenWrong: 0,
      totalNet: 72.5,
      createdAt: now,
    })
  );
});

test("SmartNote & TopicProgress: owner CRUD succeeds, cross-user & identity spoofing fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);

  const noteRef = aliceDb.collection("users").doc(ALICE_UID).collection("smartNotes").doc("note_1");
  await assertSucceeds(
    noteRef.set({
      userId: ALICE_UID,
      title: "Üslü Sayılar Özeti",
      subject: "Matematik",
      content: "Tabanlar aynıysa çarpımda üsler toplanır.",
      pinned: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    noteRef.update({
      pinned: false,
      updatedAt: updated,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("smartNotes").doc("note_1").delete());

  const topicRef = aliceDb.collection("users").doc(ALICE_UID).collection("topicProgress").doc("mat_temel_kavramlar");
  await assertSucceeds(
    topicRef.set({
      userId: ALICE_UID,
      subjectId: "mat",
      topicTitle: "Temel Kavramlar",
      completed: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    topicRef.update({
      completed: false,
      updatedAt: updated,
    })
  );
  // Spoofing userId rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("topicProgress").doc("spoof_1").set({
      userId: BOB_UID,
      subjectId: "mat",
      topicTitle: "Spoof",
      completed: true,
      createdAt: created,
      updatedAt: created,
    })
  );
});
