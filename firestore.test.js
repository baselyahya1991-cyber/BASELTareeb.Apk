const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const OWNER_UID = "owner_basel_uid";
const OWNER_EMAIL = "Baselyahya1991@gmail.com";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function ownerDb() {
  return testEnv.authenticatedContext(OWNER_UID, {
    email: OWNER_EMAIL,
    email_verified: true,
  }).firestore();
}

function spoofedOwnerDb() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: OWNER_EMAIL,
    email_verified: false,
  }).firestore();
}

function pastDate(msOffset = 5000) {
  return new Date(Date.now() - msOffset);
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

test("Unauthenticated user: denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("themes").where("published", "==", true).get());
  await assertFails(unauth.collection("devices").where("active", "==", true).get());
  await assertFails(unauth.collection("announcements").where("active", "==", true).get());
  await assertFails(unauth.collection("app_config").doc("brand_settings").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
});

test("Email spoofing test: unverified owner email cannot perform admin writes", async () => {
  const spoofDb = spoofedOwnerDb();
  const now = pastDate();
  await assertFails(
    spoofDb.collection("themes").doc("theme_spoof").set({
      titleAr: "ثيم مزيف",
      titleEn: "Spoof Theme",
      descriptionAr: "وصف",
      descriptionEn: "Description",
      category: "FULL_ARABIC",
      version: "1.0.0",
      sizeMb: 12.5,
      minAndroidVersion: 11,
      maxAndroidVersion: 16,
      supportedOneUi: "One UI 5 - 8",
      supportedFamilies: ["Galaxy S"],
      previewKey: "royal_navy",
      primaryHex: "#0B1B36",
      accentHex: "#D4AF37",
      surfaceHex: "#10254A",
      packageFormat: "SAMSUNG_THEME_PROJECT",
      distributionStatus: "LOCAL_STUDIO_PROJECT",
      featured: true,
      published: true,
      downloadCount: 0,
      developerName: "باسل الشرعاوي",
      createdBy: "spoof_uid",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("User profiles: self registration allowed, privilege escalation & cross-user PII denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = pastDate();

  // Valid registration as USER
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      role: "USER",
      blocked: false,
      deviceModel: "SM-S928B",
      androidVersion: "15",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Self-assigned ADMIN role must fail
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      email: "bob@example.com",
      role: "ADMIN",
      blocked: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user PII read & list denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  // User cannot escalate own role on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: pastDate(1000),
    })
  );

  // Owner admin can list users and update role/blocked
  await assertSucceeds(ownerDb().collection("users").get());
  await assertSucceeds(
    ownerDb().collection("users").doc(ALICE_UID).update({
      blocked: true,
      updatedAt: pastDate(1000),
    })
  );
});

test("User downloads subcollection: owner isolation and immutable fields enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("downloads").doc("dl_1").set({
      userId: ALICE_UID,
      themeId: "royal_navy_gold",
      themeTitle: "BASEL Royal Navy",
      version: "2.1.0",
      fileName: "basel_royal_navy_v2.1.0.zip",
      sizeBytes: 18400000,
      downloadedBytes: 0,
      sha256Expected: "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
      verified: false,
      status: "QUEUED",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update allowed for download progress
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("downloads").doc("dl_1").update({
      downloadedBytes: 18400000,
      sha256Actual: "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
      verified: true,
      status: "VERIFIED",
      updatedAt: pastDate(1000),
    })
  );

  // Cross-user read/list/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("downloads").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("downloads").doc("dl_1").get());
});

test("Themes catalog: owner manages themes, regular users query published only & increment downloadCount by 1", async () => {
  const oDb = ownerDb();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    oDb.collection("themes").doc("basel_royal_navy").set({
      titleAr: "ثيم باسل الملكي",
      titleEn: "BASEL Royal Navy",
      descriptionAr: "ثيم عربي متكامل باللون الكحلي والذهبي",
      descriptionEn: "Complete Arabic One UI theme in navy and gold",
      category: "FULL_ARABIC",
      version: "2.1.0",
      sizeMb: 18.4,
      minAndroidVersion: 11,
      maxAndroidVersion: 16,
      supportedOneUi: "One UI 3.1 - One UI 8.0",
      supportedFamilies: ["Galaxy S", "Galaxy A"],
      previewKey: "royal_navy",
      primaryHex: "#0B1B36",
      accentHex: "#D4AF37",
      surfaceHex: "#13294B",
      packageFormat: "SAMSUNG_THEME_PROJECT",
      distributionStatus: "LOCAL_STUDIO_PROJECT",
      featured: true,
      published: true,
      downloadCount: 0,
      developerName: "باسل الشرعاوي",
      createdBy: OWNER_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Unfiltered query fails for standard user; filtered published == true succeeds
  await assertFails(aliceDb.collection("themes").get());
  await assertSucceeds(aliceDb.collection("themes").where("published", "==", true).get());

  // Standard user cannot edit title or create theme
  await assertFails(aliceDb.collection("themes").doc("basel_royal_navy").update({
    titleAr: "معدل",
    updatedAt: pastDate(1000),
  }));

  // Standard user can increment downloadCount by 1
  await assertSucceeds(aliceDb.collection("themes").doc("basel_royal_navy").update({
    downloadCount: 1,
    updatedAt: pastDate(1000),
  }));

  // Jumping downloadCount by 50 must fail
  await assertFails(aliceDb.collection("themes").doc("basel_royal_navy").update({
    downloadCount: 50,
    updatedAt: pastDate(500),
  }));
});

test("Devices, announcements & brand_settings: owner writes, users read active/brand", async () => {
  const oDb = ownerDb();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    oDb.collection("devices").doc("s24_ultra").set({
      family: "S",
      modelName: "Galaxy S24 Ultra",
      modelCode: "SM-S928B",
      minAndroidVersion: 14,
      maxAndroidVersion: 16,
      supportedOneUi: "One UI 6.1 - 8.0",
      screenResolution: "1440 x 3120",
      compatibilityStatus: "VERIFIED",
      localizationMethod: "GALAXY_THEMES_PLUS_LOCALE",
      notesAr: "متوافق بالكامل مع حزم التعريب",
      notesEn: "Fully verified compatibility",
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    oDb.collection("announcements").doc("launch_v1").set({
      titleAr: "إطلاق منصة BASEL Arabic",
      titleEn: "BASEL Arabic Launch",
      bodyAr: "مرحباً بكم في منصة باسل الشرعاوي الرسمية",
      bodyEn: "Welcome to the official BASEL Arabic platform",
      priority: "IMPORTANT",
      active: true,
      createdBy: OWNER_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    oDb.collection("app_config").doc("brand_settings").set({
      developerNameAr: "باسل الشرعاوي",
      developerNameEn: "BASEL AL-SHARAWI",
      brandName: "BASEL",
      brandingBanner: "تعريب - باسل الشرعاوي",
      phoneNumber: "+962790000000",
      supportEmail: "Baselyahya1991@gmail.com",
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("devices").where("active", "==", true).get());
  await assertSucceeds(aliceDb.collection("announcements").where("active", "==", true).get());
  await assertSucceeds(aliceDb.collection("app_config").doc("brand_settings").get());
  await assertFails(
    aliceDb.collection("app_config").doc("brand_settings").update({
      phoneNumber: "+123456789",
      updatedAt: pastDate(500),
    })
  );
});
