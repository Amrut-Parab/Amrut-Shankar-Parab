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
const ADMIN_UID = "admin_789";
const ADMIN_EMAIL = "amrutparabamrut@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validBusinessPayload(ownerUid, overrides = {}) {
  const now = new Date(Date.now() - 1000);
  return {
    ownerUserId: ownerUid,
    businessName: "Pernem Rapid Plumbing",
    ownerName: "Suresh Naik",
    mobileNumber: "9822112233",
    whatsappNumber: "9822112233",
    email: "suresh@pernemworks.in",
    categoryId: "cat_plumber",
    categoryName: "Plumber",
    serviceDescription: "24x7 plumbing and tank repairs across Pernem and North Goa.",
    address: "Shop 2, Pernem Market",
    village: "Pernem Town",
    town: "Pernem",
    district: "North Goa",
    pinCode: "403512",
    googleMapsLink: "https://maps.google.com/?q=Pernem,Goa",
    photoUris: "",
    workingHours: "8 AM - 8 PM",
    yearsOfExperience: 6,
    status: "PENDING",
    planType: "FREE",
    isFeatured: false,
    isVerified: false,
    isDemo: false,
    viewsCount: 0,
    callClicks: 0,
    whatsappClicks: 0,
    averageRating: 0,
    reviewCount: 0,
    createdAt: now,
    updatedAt: now,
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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users are denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("businesses").where("status", "==", "APPROVED").get());
  await assertFails(unauthDb.collection("categories").where("isActive", "==", true).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set({
    userId: ALICE_UID,
    name: "Alice",
    email: "alice@example.com",
    phone: "9822001100",
    role: "CUSTOMER",
    preferredLanguage: "en",
    createdAt: new Date(Date.now() - 1000),
    updatedAt: new Date(Date.now() - 1000),
  }));
});

test("User profile PII isolation and RBAC anti-escalation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 1000);

  // Alice cannot self-register as ADMIN
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).set({
    userId: ALICE_UID,
    name: "Alice",
    email: "alice@example.com",
    phone: "9822001100",
    role: "ADMIN",
    preferredLanguage: "en",
    createdAt: now,
    updatedAt: now,
  }));

  // Alice cannot write to /admins
  await assertFails(aliceDb.collection("admins").doc(ALICE_UID).set({ createdAt: now }));

  // Alice creates valid CUSTOMER profile
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set({
    userId: ALICE_UID,
    name: "Alice",
    email: "alice@example.com",
    phone: "9822001100",
    role: "CUSTOMER",
    preferredLanguage: "en",
    createdAt: now,
    updatedAt: now,
  }));

  // Bob cannot read Alice's PII profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  // Alice cannot escalate her own role to ADMIN
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({
    role: "ADMIN",
    updatedAt: new Date(Date.now() - 500),
  }));
});

test("Email spoofing test: unverified admin email is rejected", async () => {
  const spoofedDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  await assertFails(spoofedDb.collection("categories").doc("cat_test").set({
    name: "Spoof",
    iconKey: "other",
    sortOrder: 99,
    isActive: true,
  }));
});

test("Business registration, owner edit bounds, admin approval, and query alignment", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();

  // Owner cannot register business already APPROVED or FEATURED
  await assertFails(aliceDb.collection("businesses").doc("biz_cheat").set(
    validBusinessPayload(ALICE_UID, { status: "APPROVED" }),
  ));

  // Shadow field test ("id" or ghost key) is rejected
  await assertFails(aliceDb.collection("businesses").doc("biz_shadow").set(
    validBusinessPayload(ALICE_UID, { id: "biz_shadow" }),
  ));

  // Valid PENDING business registration succeeds
  await assertSucceeds(aliceDb.collection("businesses").doc("biz_1").set(
    validBusinessPayload(ALICE_UID),
  ));

  // Bob cannot read Alice's PENDING business directly
  await assertFails(bobDb.collection("businesses").doc("biz_1").get());

  // Unfiltered business list query fails for non-admin
  await assertFails(bobDb.collection("businesses").get());

  // Alice cannot self-approve her business
  await assertFails(aliceDb.collection("businesses").doc("biz_1").update({
    status: "APPROVED",
    updatedAt: new Date(Date.now() - 500),
  }));

  // Alice can update her own allowed fields
  await assertSucceeds(aliceDb.collection("businesses").doc("biz_1").update({
    workingHours: "7 AM - 9 PM",
    updatedAt: new Date(Date.now() - 500),
  }));

  // Verified Admin approves and verifies the business
  await assertSucceeds(adminDb.collection("businesses").doc("biz_1").update({
    status: "APPROVED",
    isVerified: true,
    updatedAt: new Date(Date.now() - 400),
  }));

  // Now Bob's aligned APPROVED query succeeds
  await assertSucceeds(bobDb.collection("businesses").where("status", "==", "APPROVED").get());
});

test("Reviews, favourites, reports, and manual subscriptions", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 1000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("businesses").doc("biz_1").set(
      validBusinessPayload(ALICE_UID, { status: "APPROVED" }),
    );
  });

  // Bob submits review & favourite
  await assertSucceeds(bobDb.collection("reviews").doc("rev_1").set({
    businessId: "biz_1",
    userId: BOB_UID,
    userName: "Bob",
    rating: 5,
    comment: "Great reliable technician in Pernem!",
    serviceDate: "2026-12-08",
    isHidden: false,
    createdAt: now,
    updatedAt: now,
  }));

  await assertSucceeds(bobDb.collection("favourites").doc(`${BOB_UID}_biz_1`).set({
    userId: BOB_UID,
    businessId: "biz_1",
    createdAt: now,
  }));

  // Bob submits report; Alice cannot read Bob's private report
  await assertSucceeds(bobDb.collection("reports").doc("rep_1").set({
    businessId: "biz_1",
    businessName: "Pernem Rapid Plumbing",
    reporterUserId: BOB_UID,
    reporterName: "Bob",
    reason: "Wrong phone",
    details: "Number unreachable",
    status: "OPEN",
    createdAt: now,
    updatedAt: now,
  }));
  await assertFails(aliceDb.collection("reports").doc("rep_1").get());

  // Alice submits ₹199 manual subscription; Bob cannot read it; Admin approves it
  await assertSucceeds(aliceDb.collection("subscriptions").doc("sub_1").set({
    businessId: "biz_1",
    businessName: "Pernem Rapid Plumbing",
    ownerUserId: ALICE_UID,
    planType: "PREMIUM",
    amountInr: 199,
    paymentReference: "UTR403512001122",
    proofImageUri: "",
    status: "PENDING_APPROVAL",
    createdAt: now,
    updatedAt: now,
  }));
  await assertFails(bobDb.collection("subscriptions").doc("sub_1").get());
  await assertFails(aliceDb.collection("subscriptions").doc("sub_1").update({
    status: "ACTIVE",
    updatedAt: new Date(Date.now() - 300),
  }));
  await assertSucceeds(adminDb.collection("subscriptions").doc("sub_1").update({
    status: "ACTIVE",
    startsAt: Date.now(),
    expiresAt: Date.now() + 30 * 86400000,
    updatedAt: new Date(Date.now() - 300),
  }));
});
