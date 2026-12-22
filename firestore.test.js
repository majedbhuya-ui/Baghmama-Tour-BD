const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_majed";
const ADMIN_EMAIL = "majedbhuya@gmail.com";
const PLAYER_A = "player_alice";
const PLAYER_B = "player_bob";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminDb() {
  return testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
}

function spoofedAdminDb() {
  return testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
}

function playerDb(uid, email = "player@example.com") {
  return testEnv
    .authenticatedContext(uid, { email, email_verified: true })
    .firestore();
}

function validTournamentPayload(overrides = {}) {
  const ts = new Date(Date.now() - 2000);
  return {
    title: "Gopalbhar Solo Rush",
    category: "SOLO",
    mapName: "Bermuda",
    scheduleText: "Tonight 9 PM",
    entryFee: 30,
    prizePool: 1000,
    perKillPrize: 15,
    totalSlots: 48,
    filledSlots: 0,
    status: "UPCOMING",
    rulesText: "Mobile only",
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validRegPayload(tournamentId, uid, overrides = {}) {
  const ts = new Date(Date.now() - 1000);
  return {
    tournamentId,
    tournamentTitle: "Gopalbhar Solo Rush",
    tournamentCategory: "SOLO",
    tournamentMap: "Bermuda",
    tournamentSchedule: "Tonight 9 PM",
    userId: uid,
    userEmail: "player@example.com",
    userName: "Alice",
    ffName: "AlicePro",
    ffUid: "123456789",
    bkashNumber: "01712345678",
    trxId: "BKL9X2M4P1",
    entryFee: 30,
    status: "PENDING",
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("tournaments").get());
  await assertFails(db.collection("app_config").doc("branding").get());
  await assertFails(db.collection("match_rooms").doc("t1").get());
  await assertFails(db.collection("registrations").doc("t1_u1").get());
  await assertFails(db.collection("results").get());
});

test("Spoofed admin email with email_verified=false is strictly denied", async () => {
  const spoof = spoofedAdminDb();
  const ts = new Date(Date.now() - 1000);
  await assertFails(
    spoof.collection("app_config").doc("branding").set({
      appName: "Hacked",
      bkashNumber: "01700000000",
      updatedAt: ts,
    })
  );
  await assertFails(spoof.collection("tournaments").doc("t1").set(validTournamentPayload()));
  await assertFails(
    spoof.collection("match_rooms").doc("t1").set({
      tournamentId: "t1",
      roomId: "999",
      roomPassword: "secret",
      updatedAt: ts,
    })
  );
});

test("Verified admin can update live branding, sponsor banner, and tournaments", async () => {
  const db = adminDb();
  const ts = new Date(Date.now() - 1000);

  await assertSucceeds(
    db.collection("app_config").doc("branding").set({
      appName: "Gopalbhar Tour BD",
      logoUrl: "",
      bkashNumber: "01711223344",
      bkashInstructionBn: "Send Money",
      bkashInstructionEn: "Send Money",
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    db.collection("app_config").doc("sponsor").set({
      enabled: true,
      title: "Sponsor Title",
      subtitle: "Join Now",
      imageUrl: "",
      linkUrl: "https://youtube.com",
      updatedAt: ts,
    })
  );

  // Reject unsafe non-HTTPS sponsor link
  await assertFails(
    db.collection("app_config").doc("sponsor").set({
      enabled: true,
      title: "Bad Link",
      imageUrl: "",
      linkUrl: "javascript:alert(1)",
      updatedAt: ts,
    })
  );

  await assertSucceeds(db.collection("tournaments").doc("t1").set(validTournamentPayload()));
  await assertSucceeds(playerDb(PLAYER_A).collection("tournaments").get());
  await assertFails(playerDb(PLAYER_A).collection("tournaments").doc("t2").set(validTournamentPayload()));
});

test("CRITICAL: Room ID & Password strictly locked to Admin and APPROVED players only", async () => {
  const ts = new Date(Date.now() - 2000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("tournaments").doc("t1").set(validTournamentPayload());
    await db.collection("match_rooms").doc("t1").set({
      tournamentId: "t1",
      roomId: "44556677",
      roomPassword: "FF99",
      notice: "Start in 10 mins",
      updatedAt: ts,
    });
  });

  const alice = playerDb(PLAYER_A);
  const bob = playerDb(PLAYER_B);
  const admin = adminDb();

  // Admin can read
  await assertSucceeds(admin.collection("match_rooms").doc("t1").get());

  // Unregistered player denied
  await assertFails(alice.collection("match_rooms").doc("t1").get());
  await assertFails(alice.collection("match_rooms").get());

  // Alice registers (PENDING)
  await assertSucceeds(
    alice.collection("registrations").doc(`t1_${PLAYER_A}`).set(validRegPayload("t1", PLAYER_A))
  );

  // PENDING player CANNOT read room credentials
  await assertFails(alice.collection("match_rooms").doc("t1").get());

  // Player CANNOT self-approve
  await assertFails(
    alice.collection("registrations").doc(`t1_${PLAYER_A}`).update({
      status: "APPROVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Player CANNOT spoof entryFee
  await assertFails(
    bob.collection("registrations").doc(`t1_${PLAYER_B}`).set(validRegPayload("t1", PLAYER_B, { entryFee: 0 }))
  );

  // Admin approves Alice
  await assertSucceeds(
    admin.collection("registrations").doc(`t1_${PLAYER_A}`).update({
      status: "APPROVED",
      rejectionReason: "",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // APPROVED player CAN read room credentials!
  await assertSucceeds(alice.collection("match_rooms").doc("t1").get());

  // Bob (still not approved) CANNOT read room credentials
  await assertFails(bob.collection("match_rooms").doc("t1").get());
});

test("Registrations query alignment & PII isolation", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("tournaments").doc("t1").set(validTournamentPayload());
    await db.collection("registrations").doc(`t1_${PLAYER_A}`).set(validRegPayload("t1", PLAYER_A));
    await db.collection("registrations").doc(`t1_${PLAYER_B}`).set(validRegPayload("t1", PLAYER_B));
  });

  const alice = playerDb(PLAYER_A);
  // Scoped query matches Kotlin repo
  await assertSucceeds(alice.collection("registrations").where("userId", "==", PLAYER_A).get());
  // Unfiltered query denied for regular player
  await assertFails(alice.collection("registrations").get());
  // Cross-user get denied
  await assertFails(alice.collection("registrations").doc(`t1_${PLAYER_B}`).get());
  // Admin can list all
  await assertSucceeds(adminDb().collection("registrations").get());
});

test("User profile PII isolation", async () => {
  const ts = new Date(Date.now() - 1000);
  const alice = playerDb(PLAYER_A);
  const bob = playerDb(PLAYER_B);

  await assertSucceeds(
    alice.collection("users").doc(PLAYER_A).set({
      userId: PLAYER_A,
      displayName: "Alice",
      email: "alice@example.com",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(bob.collection("users").doc(PLAYER_A).get());
  await assertFails(bob.collection("users").get());
  await assertSucceeds(adminDb().collection("users").get());
});

test("Results readable by signed-in users, writable only by verified admin", async () => {
  const ts = new Date(Date.now() - 1000);
  const entry = {
    tournamentId: "t1",
    tournamentTitle: "Solo Rush",
    category: "SOLO",
    playerName: "AlicePro",
    ffUid: "123456789",
    rank: 1,
    kills: 8,
    prizeWon: 500,
    publishedAt: ts,
  };
  await assertFails(playerDb(PLAYER_A).collection("results").doc("r1").set(entry));
  await assertSucceeds(adminDb().collection("results").doc("r1").set(entry));
  await assertSucceeds(playerDb(PLAYER_A).collection("results").get());
});

test("Players CANNOT self-modify walletBalance or banned flag", async () => {
  const ts = new Date(Date.now() - 1000);
  const alice = playerDb(PLAYER_A);

  // Cannot create profile with nonzero balance or banned=true
  await assertFails(
    alice.collection("users").doc(PLAYER_A).set({
      userId: PLAYER_A,
      displayName: "Alice",
      walletBalance: 500,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    alice.collection("users").doc(PLAYER_A).set({
      userId: PLAYER_A,
      displayName: "Alice",
      banned: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Create valid profile
  await assertSucceeds(
    alice.collection("users").doc(PLAYER_A).set({
      userId: PLAYER_A,
      displayName: "Alice",
      email: "alice@example.com",
      walletBalance: 0,
      banned: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Cannot directly edit walletBalance or banned
  await assertFails(
    alice.collection("users").doc(PLAYER_A).update({
      walletBalance: 9999,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    alice.collection("users").doc(PLAYER_A).update({
      banned: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Verified admin CAN credit wallet and ban/unban
  await assertSucceeds(
    adminDb().collection("users").doc(PLAYER_A).update({
      walletBalance: 200,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    adminDb().collection("users").doc(PLAYER_A).update({
      banned: true,
      banReason: "Cheating in Solo Rush",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Deposit & Withdraw requests: player creates PENDING, cannot self-approve or overdraw", async () => {
  const ts = new Date(Date.now() - 1000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(PLAYER_A).set({
      userId: PLAYER_A,
      displayName: "Alice",
      walletBalance: 100,
      banned: false,
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const alice = playerDb(PLAYER_A);
  const bob = playerDb(PLAYER_B);
  const admin = adminDb();

  // Valid DEPOSIT request (PENDING)
  await assertSucceeds(
    alice.collection("wallet_transactions").doc("dep1").set({
      userId: PLAYER_A,
      userName: "Alice",
      type: "DEPOSIT",
      amount: 150,
      status: "PENDING",
      bkashNumber: "01712345678",
      trxId: "DEP12345",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Cannot self-approve deposit
  await assertFails(
    alice.collection("wallet_transactions").doc("dep2").set({
      userId: PLAYER_A,
      userName: "Alice",
      type: "DEPOSIT",
      amount: 150,
      status: "APPROVED",
      bkashNumber: "01712345678",
      trxId: "DEP12346",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    alice.collection("wallet_transactions").doc("dep1").update({
      status: "APPROVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Withdraw within balance succeeds (PENDING)
  await assertSucceeds(
    alice.collection("wallet_transactions").doc("wd1").set({
      userId: PLAYER_A,
      userName: "Alice",
      type: "WITHDRAW",
      amount: 100,
      status: "PENDING",
      bkashNumber: "01712345678",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Withdraw exceeding balance fails
  await assertFails(
    alice.collection("wallet_transactions").doc("wd_over").set({
      userId: PLAYER_A,
      userName: "Alice",
      type: "WITHDRAW",
      amount: 500,
      status: "PENDING",
      bkashNumber: "01712345678",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Scoped query isolation
  await assertSucceeds(alice.collection("wallet_transactions").where("userId", "==", PLAYER_A).get());
  await assertFails(alice.collection("wallet_transactions").get());
  await assertFails(bob.collection("wallet_transactions").doc("dep1").get());
  await assertSucceeds(admin.collection("wallet_transactions").get());

  // Admin can approve deposit
  await assertSucceeds(
    admin.collection("wallet_transactions").doc("dep1").update({
      status: "APPROVED",
      rejectionReason: "",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Atomic wallet-paid match entry: valid succeeds & unlocks room; tampered fails", async () => {
  const ts = new Date(Date.now() - 2000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(PLAYER_A).set({
      userId: PLAYER_A,
      displayName: "Alice",
      walletBalance: 100,
      banned: false,
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("tournaments").doc("t1").set(validTournamentPayload({ entryFee: 30, filledSlots: 0 }));
    await db.collection("match_rooms").doc("t1").set({
      tournamentId: "t1",
      roomId: "778899",
      roomPassword: "BAGH",
      updatedAt: ts,
    });
  });

  const alice = playerDb(PLAYER_A);
  const nowTs = new Date(Date.now() - 500);
  const txId = `entry_t1_${PLAYER_A}`;

  // Spoofed amount batch (trying to pay 10 instead of 30) MUST fail
  const badBatch = alice.batch();
  badBatch.set(alice.collection("wallet_transactions").doc(txId), {
    userId: PLAYER_A,
    userName: "Alice",
    type: "MATCH_ENTRY",
    amount: 10,
    status: "APPROVED",
    tournamentId: "t1",
    createdAt: nowTs,
    updatedAt: nowTs,
  });
  badBatch.set(
    alice.collection("registrations").doc(`t1_${PLAYER_A}`),
    validRegPayload("t1", PLAYER_A, {
      paymentMethod: "WALLET",
      bkashNumber: "WALLET",
      trxId: "W-T1",
      entryFee: 10,
      status: "APPROVED",
      createdAt: nowTs,
      updatedAt: nowTs,
    })
  );
  badBatch.update(alice.collection("users").doc(PLAYER_A), {
    walletBalance: 90,
    lastWalletTxId: txId,
    updatedAt: nowTs,
  });
  badBatch.update(alice.collection("tournaments").doc("t1"), {
    filledSlots: 1,
    updatedAt: nowTs,
  });
  await assertFails(badBatch.commit());

  // Valid atomic wallet entry batch succeeds!
  const goodBatch = alice.batch();
  goodBatch.set(alice.collection("wallet_transactions").doc(txId), {
    userId: PLAYER_A,
    userName: "Alice",
    type: "MATCH_ENTRY",
    amount: 30,
    status: "APPROVED",
    tournamentId: "t1",
    createdAt: nowTs,
    updatedAt: nowTs,
  });
  goodBatch.set(
    alice.collection("registrations").doc(`t1_${PLAYER_A}`),
    validRegPayload("t1", PLAYER_A, {
      paymentMethod: "WALLET",
      bkashNumber: "WALLET",
      trxId: "W-T1",
      entryFee: 30,
      status: "APPROVED",
      createdAt: nowTs,
      updatedAt: nowTs,
    })
  );
  goodBatch.update(alice.collection("users").doc(PLAYER_A), {
    walletBalance: 70,
    lastWalletTxId: txId,
    updatedAt: nowTs,
  });
  goodBatch.update(alice.collection("tournaments").doc("t1"), {
    filledSlots: 1,
    updatedAt: nowTs,
  });
  await assertSucceeds(goodBatch.commit());

  // Wallet-paid APPROVED player can immediately read Room ID & Password!
  await assertSucceeds(alice.collection("match_rooms").doc("t1").get());
});

test("Banned player is strictly locked out of registrations, wallet actions, and rooms", async () => {
  const ts = new Date(Date.now() - 2000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(PLAYER_A).set({
      userId: PLAYER_A,
      displayName: "Cheater",
      walletBalance: 200,
      banned: true,
      banReason: "Headshot hack",
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("tournaments").doc("t1").set(validTournamentPayload());
    await db.collection("registrations").doc(`t1_${PLAYER_A}`).set(validRegPayload("t1", PLAYER_A, { status: "APPROVED" }));
    await db.collection("match_rooms").doc("t1").set({
      tournamentId: "t1",
      roomId: "112233",
      roomPassword: "NOPE",
      updatedAt: ts,
    });
  });

  const banned = playerDb(PLAYER_A);
  // Cannot read room even if previously approved
  await assertFails(banned.collection("match_rooms").doc("t1").get());
  // Cannot submit new registration
  await assertFails(
    banned.collection("registrations").doc(`t2_${PLAYER_A}`).set(validRegPayload("t2", PLAYER_A))
  );
  // Cannot submit deposit or withdraw request
  await assertFails(
    banned.collection("wallet_transactions").doc("dep_ban").set({
      userId: PLAYER_A,
      userName: "Cheater",
      type: "DEPOSIT",
      amount: 50,
      status: "PENDING",
      bkashNumber: "01712345678",
      trxId: "BAN12345",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  // Admin can still refund a banned user if needed
  await assertSucceeds(
    adminDb().collection("wallet_transactions").doc("ref_admin").set({
      userId: PLAYER_A,
      userName: "Cheater",
      type: "REFUND",
      amount: 30,
      status: "APPROVED",
      note: "Refund before ban",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Player can edit own profile (name, safe data:image/https photoUrl, ffName, ffUid) without touching balance", async () => {
  const ts = new Date(Date.now() - 2000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(PLAYER_A).set({
      userId: PLAYER_A,
      displayName: "Alice",
      email: "alice@example.com",
      photoUrl: "https://example.com/google.jpg",
      walletBalance: 250,
      banned: false,
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const alice = playerDb(PLAYER_A);
  const nowTs = new Date(Date.now() - 500);

  // Valid update with base64 compressed JPEG data URI
  await assertSucceeds(
    alice.collection("users").doc(PLAYER_A).update({
      displayName: "Bagh Mama Pro",
      photoUrl: "data:image/jpeg;base64,/9j/4AAQSkZJRg==",
      ffName: "BMPro",
      ffUid: "987654321",
      updatedAt: nowTs,
    })
  );

  // Valid reset to HTTPS URL
  await assertSucceeds(
    alice.collection("users").doc(PLAYER_A).update({
      photoUrl: "https://example.com/google.jpg",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Reject unsafe photoUrl schemes
  await assertFails(
    alice.collection("users").doc(PLAYER_A).update({
      photoUrl: "javascript:alert(1)",
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    alice.collection("users").doc(PLAYER_A).update({
      photoUrl: "http://insecure.example.com/pic.png",
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Reject updating profile alongside walletBalance tampering
  await assertFails(
    alice.collection("users").doc(PLAYER_A).update({
      displayName: "Hacker",
      walletBalance: 99999,
      updatedAt: new Date(Date.now() - 300),
    })
  );
});

test("Admin can withdraw (ADMIN_DEBIT) user balance down to 0; negative balance & player forgery denied", async () => {
  const ts = new Date(Date.now() - 2000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(PLAYER_A).set({
      userId: PLAYER_A,
      displayName: "BugUser",
      email: "bug@example.com",
      walletBalance: 500,
      banned: false,
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const admin = adminDb();
  const alice = playerDb(PLAYER_A);
  const nowTs = new Date(Date.now() - 500);

  // Player CANNOT forge ADMIN_DEBIT or ADMIN_CREDIT transaction
  await assertFails(
    alice.collection("wallet_transactions").doc("fake_debit").set({
      userId: PLAYER_A,
      userName: "BugUser",
      type: "ADMIN_DEBIT",
      amount: 100,
      status: "APPROVED",
      note: "Forged",
      createdAt: nowTs,
      updatedAt: nowTs,
    })
  );
  await assertFails(
    alice.collection("wallet_transactions").doc("fake_credit").set({
      userId: PLAYER_A,
      userName: "BugUser",
      type: "ADMIN_CREDIT",
      amount: 1000,
      status: "APPROVED",
      note: "Forged",
      createdAt: nowTs,
      updatedAt: nowTs,
    })
  );

  // Even admin CANNOT set a negative walletBalance
  await assertFails(
    admin.collection("users").doc(PLAYER_A).update({
      walletBalance: -50,
      updatedAt: nowTs,
    })
  );

  // Admin CAN atomically withdraw full bugged balance to 0 with ADMIN_DEBIT log
  const batch = admin.batch();
  batch.update(admin.collection("users").doc(PLAYER_A), {
    walletBalance: 0,
    updatedAt: nowTs,
  });
  batch.set(admin.collection("wallet_transactions").doc("admin_wd_1"), {
    userId: PLAYER_A,
    userEmail: "bug@example.com",
    userName: "BugUser",
    type: "ADMIN_DEBIT",
    amount: 500,
    status: "APPROVED",
    note: "Bug exploit deduction",
    createdAt: nowTs,
    updatedAt: nowTs,
  });
  await assertSucceeds(batch.commit());
});

