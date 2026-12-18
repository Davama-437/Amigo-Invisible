const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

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

test("Unauthenticated user cannot read or write user profile, cards, or pack_history", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("cards").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Pirate",
      coins: 1000,
      freePacks: 5,
      packsOpened: 0,
      onePieceUniqueCount: 0,
      jojoUniqueCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Authenticated owner can create and update UserProfile with valid Kotlin payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Luffy Collector",
      coins: 1000,
      freePacks: 5,
      packsOpened: 0,
      mixedPacksOpened: 0,
      onePiecePacksOpened: 0,
      jojoPacksOpened: 0,
      onePieceUniqueCount: 0,
      jojoUniqueCount: 0,
      claimedMissions: [],
      repeatableClaims: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid pack-open update action (awards +1 freePack per new character)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 1000,
      freePacks: 9,
      packsOpened: 1,
      mixedPacksOpened: 1,
      onePiecePacksOpened: 0,
      jojoPacksOpened: 0,
      onePieceUniqueCount: 3,
      jojoUniqueCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Valid mission claim update action
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      freePacks: 10,
      claimedMissions: ["mission_open_1"],
      repeatableClaims: 0,
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 500,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation blocks Bob from reading or writing Alice's cards and profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cards").doc("OP-001").set({
      userId: ALICE_UID,
      cardId: "OP-001",
      album: "ONE_PIECE",
      rarity: "LEGENDARY",
      count: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cards").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("cards").doc("OP-001").update({
      count: 99,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("CollectedCard validates @DocumentId exclusion, album/rarity enums, and immutable metadata", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 4000);

  // Valid create + increment update + list query
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cards").doc("JJ-001").set({
      userId: ALICE_UID,
      cardId: "JJ-001",
      album: "JOJO",
      rarity: "LEGENDARY",
      count: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cards").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cards").doc("JJ-001").update({
      count: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject unexpected @DocumentId 'id' key inside body
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cards").doc("OP-002").set({
      id: "OP-002",
      userId: ALICE_UID,
      cardId: "OP-002",
      album: "ONE_PIECE",
      rarity: "EPIC",
      count: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid rarity enum or changing album on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cards").doc("OP-003").set({
      userId: ALICE_UID,
      cardId: "OP-003",
      album: "POKEMON",
      rarity: "MYTHIC",
      count: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cards").doc("JJ-001").update({
      rarity: "COMMON",
      count: 3,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("PackOpeningRecord creates cleanly and rejects updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("pack_history").doc("pull_1").set({
      userId: ALICE_UID,
      packType: "MIXED",
      cardIds: ["OP-001", "JJ-003", "OP-015", "JJ-012", "OP-018"],
      coinsEarned: 45,
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("pack_history").get()
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("pack_history").doc("pull_1").update({
      coinsEarned: 9999,
    })
  );
});
