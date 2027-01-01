const test = require("node:test");
const fs = require("node:fs");
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");

const PROJECT_ID = "demo-no-project";
const DATABASE_ID = "ai-studio-android-vakilsea-0c58b669-4839-4d2b-a356-2985d805653a";

let testEnv;

function validTimestamp() {
  return new Date(Date.now() - 1000);
}

function futureTimestamp() {
  return new Date(Date.now() + 60000);
}

function validContentPayload() {
  return {
    heroHeadline: "Your Legal Shield,",
    heroHighlightWord: "Simplified.",
    heroSubtitle: "Verified Bar Advocates, CAs & Company Secretaries",
    priorityTag: "PRIORITY DESK",
    priorityTitle: "Instant Legal & Tax Callback",
    prioritySubtitle: "Free 5-Min Quick Chat",
    servicesHubTitle: "What do you need help with?",
    servicesHubSubtitle: "Instant court, property & compliance desk",
    liveAnnouncement: "Live updates active",
    academyBannerPath: "",
    academyTitle: "VakeelDesk Academy",
    academySubtitle: "DBRAU BA.LL.B • ₹2,000/mo EMI • Free Hostel",
    buttonConfigJson: JSON.stringify({ enotaryUrl: "https://enotary.tech/notarise" }),
    updatedAtMillis: Date.now(),
    updatedAt: validTimestamp(),
  };
}

function validPricingPayload() {
  return {
    audioCallFeeInr: 99,
    videoCallFeeInr: 499,
    rentAgreementApiBaseUrl: "",
    courtsApiBaseUrl: "",
    razorpayKeyId: "rzp_test_123",
    razorpayPaymentLinkUrl: "",
    updatedAtMillis: Date.now(),
    updatedAt: validTimestamp(),
  };
}

function validServicePayload(id = "court_marriage") {
  return {
    id,
    title: "Court Marriage Registration",
    shortTitle: "Court Marriage",
    subtitle: "Same-day Arya Samaj + Sub-Registrar support",
    category: "COURT_PERSONAL",
    startingPriceInr: 101,
    standardPriceInr: 499,
    govtFeeNote: "Govt fees actuals",
    turnaroundLabel: "1-2 Days",
    rating: "4.9",
    popular: true,
    featuredTop: true,
    isActive: true,
    requiredDocsCsv: "Aadhaar|PAN|Photos",
    updatedAtMillis: Date.now(),
    updatedAt: validTimestamp(),
  };
}

function validProfessionalPayload(id = "exp_adm_1", status = "APPROVED", userId = "admin-uid", isRecommended = true) {
  return {
    id,
    userId,
    name: "Adv. Aaryan Verma",
    role: "LAWYER",
    credentials: "LL.B, Bar Council of Delhi",
    licenseNumber: "D/4821/2018",
    experienceYears: 10,
    practiceArea: "Court Marriage, Property & Bail",
    languagesCsv: "English,Hindi",
    rating: "4.9",
    consultationsDone: "Verified",
    city: "Delhi NCR",
    phone: "+919876543210",
    email: "adv@vakeeldesk.in",
    verificationStatus: status,
    isTicketVerified: false,
    isRecommended,
    chargesLabel: "Audio ₹99 • Video ₹499",
    photoPath: "",
    nextAvailable: "Available Today",
    createdAtMillis: Date.now(),
    updatedAtMillis: Date.now(),
    updatedAt: validTimestamp(),
  };
}

function validDynamicResourcePayload(id = "res_1") {
  return {
    id,
    resourceType: "FIR_PORTAL",
    title: "UP Police FIR Search",
    subtitle: "Official CCTNS portal",
    badge: "OFFICIAL",
    targetUrl: "https://uppolice.gov.in",
    imagePath: "",
    highlighted: true,
    createdAtMillis: Date.now(),
    updatedAt: validTimestamp(),
  };
}

function validApplicationPayload(id = "app_1", userId = "user-alice") {
  return {
    id,
    userId,
    serviceId: "court_marriage",
    serviceTitle: "Court Marriage Registration",
    category: "COURT_PERSONAL",
    planName: "Special Marriage Act",
    amountInr: 101,
    businessName: "A & B",
    applicantName: "Alice",
    phone: "9876543210",
    state: "Delhi",
    notes: "Preferred date next week",
    status: "SUBMITTED",
    referenceCode: "VD-CM-1001",
    createdAtMillis: Date.now(),
    updatedAtMillis: Date.now(),
    updatedAt: validTimestamp(),
  };
}

function validConsultationPayload(id = "con_1", userId = "user-alice") {
  return {
    id,
    userId,
    expertType: "LAWYER",
    expertName: "Adv. Aaryan Verma",
    practiceArea: "Property Law",
    consultationMode: "AUDIO",
    scheduledDate: "Today",
    scheduledSlot: "4:00 PM",
    feeInr: 99,
    topicSummary: "Property deed review",
    language: "Hindi",
    status: "SCHEDULED",
    createdAtMillis: Date.now(),
    updatedAtMillis: Date.now(),
    updatedAt: validTimestamp(),
  };
}

function validVisitingCardPayload(id = "card_1", ownerUid = "pro-uid", isVerified = false) {
  return {
    id,
    ownerUid,
    fullName: "Adv. Priya Sharma",
    designation: "ADVOCATE & LEGAL CONSULTANT",
    enrollmentNumber: "UP/2019/4421",
    barCouncilOrFirm: "Bar Council of UP",
    practiceAreas: "Civil, Property & Family",
    experienceYears: 7,
    cityCourt: "District & Sessions Court, Noida",
    chamberAddress: "Chamber 42, Sector 62, Noida",
    phone: "+919876543210",
    whatsapp: "+919876543210",
    email: "priya@example.com",
    websiteOrPortal: "https://ecourts.gov.in",
    photoPath: "",
    isVerified,
    updatedAtMillis: Date.now(),
    updatedAt: validTimestamp(),
  };
}

function validBroadcastPayload(id = "notif_1", senderUid = "admin-1", audience = "PARTNERS") {
  return {
    id,
    title: "Latest SC Judgement on Bail",
    message: "Supreme Court clarifies Section 482 BNSS guidelines for anticipatory bail.",
    audience,
    category: "JUDGEMENT",
    actionUrl: "https://sci.gov.in/",
    senderUid,
    createdAtMillis: Date.now(),
    updatedAt: validTimestamp(),
  };
}

function dbFor(ctx) {
  return ctx.firestore(DATABASE_ID);
}

test.before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      host: "127.0.0.1",
      port: 8085,
      rules: fs.readFileSync("firestore.rules", "utf8"),
    },
  });
});

test.after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

test.beforeEach(async () => {
  await testEnv.clearFirestore();
});

test("Unauthenticated users can read public catalog but are denied PII reads and all writes", async () => {
  const unauth = dbFor(testEnv.unauthenticatedContext());
  await assertSucceeds(unauth.collection("app_config").doc("content").get());
  await assertSucceeds(unauth.collection("managed_services").doc("court_marriage").get());
  await assertSucceeds(unauth.collection("dynamic_resources").get());
  await assertSucceeds(unauth.collection("visiting_cards").get());

  await assertFails(unauth.collection("professionals").doc("exp_1").get());
  await assertFails(unauth.collection("service_applications").doc("app_1").get());
  await assertFails(unauth.collection("admin_secrets").doc("integrations").get());
  await assertFails(unauth.collection("app_config").doc("content").set(validContentPayload()));
  await assertFails(unauth.collection("visiting_cards").doc("card_1").set(validVisitingCardPayload("card_1", "u1", false)));
});

test("Main Admins (consult.vakeeldesk@gmail.com and buildolive4@gmail.com) can write catalog/config and authenticated Users can read live updates", async () => {
  const admin1 = dbFor(
    testEnv.authenticatedContext("admin-1", {
      email: "consult.vakeeldesk@gmail.com",
      email_verified: true,
    })
  );
  const admin2 = dbFor(
    testEnv.authenticatedContext("admin-2", {
      email: "buildolive4@gmail.com",
      email_verified: true,
    })
  );
  const alice = dbFor(
    testEnv.authenticatedContext("user-alice", {
      email: "alice@example.com",
      email_verified: true,
    })
  );

  // Main Admin 1 updates content, pricing, and secrets
  await assertSucceeds(admin1.collection("app_config").doc("content").set(validContentPayload()));
  await assertSucceeds(admin1.collection("app_config").doc("pricing").set(validPricingPayload()));
  await assertSucceeds(
    admin1.collection("admin_secrets").doc("integrations").set({
      courtsApiKey: "secret-key",
      esahayakStampApiKey: "stamp-secret",
      updatedAtMillis: Date.now(),
      updatedAt: validTimestamp(),
    })
  );

  // Main Admin 2 updates service, expert, and dynamic resource
  await assertSucceeds(admin2.collection("managed_services").doc("court_marriage").set(validServicePayload()));
  await assertSucceeds(admin2.collection("professionals").doc("exp_adm_1").set(validProfessionalPayload()));
  await assertSucceeds(admin2.collection("dynamic_resources").doc("res_1").set(validDynamicResourcePayload()));

  // Regular authenticated User reads public catalog/config immediately
  await assertSucceeds(alice.collection("app_config").doc("content").get());
  await assertSucceeds(alice.collection("app_config").doc("pricing").get());
  await assertSucceeds(alice.collection("managed_services").get());
  await assertSucceeds(alice.collection("professionals").get());
  await assertSucceeds(alice.collection("dynamic_resources").get());

  // Regular User CANNOT read admin secrets or write catalog/config
  await assertFails(alice.collection("admin_secrets").doc("integrations").get());
  await assertFails(alice.collection("app_config").doc("content").set(validContentPayload()));
  await assertFails(alice.collection("app_config").doc("pricing").set(validPricingPayload()));
  await assertFails(alice.collection("managed_services").doc("court_marriage").set(validServicePayload()));
  await assertFails(alice.collection("dynamic_resources").doc("res_1").set(validDynamicResourcePayload()));
});

test("Unverified email spoof of Main Admin is denied admin writes", async () => {
  const spoof = dbFor(
    testEnv.authenticatedContext("spoof-uid", {
      email: "buildolive4@gmail.com",
      email_verified: false,
    })
  );
  await assertFails(spoof.collection("app_config").doc("content").set(validContentPayload()));
  await assertFails(spoof.collection("managed_services").doc("court_marriage").set(validServicePayload()));
});

test("Tampered future timestamp is rejected by rules", async () => {
  const admin = dbFor(
    testEnv.authenticatedContext("admin-2", {
      email: "buildolive4@gmail.com",
      email_verified: true,
    })
  );
  await assertFails(
    admin.collection("app_config").doc("content").set({
      ...validContentPayload(),
      updatedAt: futureTimestamp(),
    })
  );
});

test("User applications and consultations enforce strict userId isolation while Admin can read and advance status", async () => {
  const alice = dbFor(testEnv.authenticatedContext("user-alice", { email: "alice@example.com", email_verified: true }));
  const bob = dbFor(testEnv.authenticatedContext("user-bob", { email: "bob@example.com", email_verified: true }));
  const admin = dbFor(
    testEnv.authenticatedContext("admin-1", {
      email: "consult.vakeeldesk@gmail.com",
      email_verified: true,
    })
  );

  // Alice creates her own application and consultation
  await assertSucceeds(alice.collection("service_applications").doc("app_1").set(validApplicationPayload("app_1", "user-alice")));
  await assertSucceeds(alice.collection("expert_consultations").doc("con_1").set(validConsultationPayload("con_1", "user-alice")));

  // Alice can query her own applications and consultations
  await assertSucceeds(alice.collection("service_applications").where("userId", "==", "user-alice").get());
  await assertSucceeds(alice.collection("expert_consultations").where("userId", "==", "user-alice").get());

  // Bob CANNOT read, update, or delete Alice's records or run unfiltered list query
  await assertFails(bob.collection("service_applications").doc("app_1").get());
  await assertFails(bob.collection("service_applications").get());
  await assertFails(bob.collection("expert_consultations").doc("con_1").get());
  await assertFails(bob.collection("service_applications").doc("app_1").delete());

  // Admin CAN list all applications and advance Alice's stage without changing userId
  await assertSucceeds(admin.collection("service_applications").get());
  await assertSucceeds(
    admin.collection("service_applications").doc("app_1").set({
      ...validApplicationPayload("app_1", "user-alice"),
      status: "DOCS_VERIFICATION",
      assignedAdvocateName: "Adv. Aaryan Verma",
    })
  );
});

test("Regular user can submit PENDING professional registration but cannot self-approve", async () => {
  const proUser = dbFor(testEnv.authenticatedContext("pro-uid", { email: "pro@example.com", email_verified: true }));
  await assertSucceeds(
    proUser.collection("professionals").doc("pro_self_1").set(validProfessionalPayload("pro_self_1", "PENDING", "pro-uid", false))
  );
  await assertFails(
    proUser.collection("professionals").doc("pro_self_2").set(validProfessionalPayload("pro_self_2", "APPROVED", "pro-uid", true))
  );
});

test("Partners can create & update their own Visiting Card while other users cannot hijack it and Admin can publish COURT_PORTAL", async () => {
  const proUser = dbFor(testEnv.authenticatedContext("pro-uid", { email: "pro@example.com", email_verified: true }));
  const otherUser = dbFor(testEnv.authenticatedContext("other-uid", { email: "other@example.com", email_verified: true }));
  const admin = dbFor(
    testEnv.authenticatedContext("admin-1", {
      email: "consult.vakeeldesk@gmail.com",
      email_verified: true,
    })
  );

  // Partner creates unverified visiting card
  await assertSucceeds(proUser.collection("visiting_cards").doc("card_1").set(validVisitingCardPayload("card_1", "pro-uid", false)));
  // Partner cannot self-verify on create
  await assertFails(proUser.collection("visiting_cards").doc("card_2").set(validVisitingCardPayload("card_2", "pro-uid", true)));
  // Other user cannot overwrite or delete proUser's card
  await assertFails(otherUser.collection("visiting_cards").doc("card_1").set(validVisitingCardPayload("card_1", "other-uid", false)));
  await assertFails(otherUser.collection("visiting_cards").doc("card_1").delete());
  // Owner can update own card without escalating isVerified
  await assertSucceeds(
    proUser.collection("visiting_cards").doc("card_1").set({
      ...validVisitingCardPayload("card_1", "pro-uid", false),
      practiceAreas: "High Court Writs & Bail",
    })
  );
  // Admin can mark card verified and publish COURT_PORTAL resource
  await assertSucceeds(admin.collection("visiting_cards").doc("card_1").set(validVisitingCardPayload("card_1", "pro-uid", true)));
  await assertSucceeds(
    admin.collection("dynamic_resources").doc("court_1").set({
      ...validDynamicResourcePayload("court_1"),
      resourceType: "COURT_PORTAL",
      title: "Allahabad High Court",
    })
  );
  await assertSucceeds(
    admin.collection("dynamic_resources").doc("hc_1").set({
      ...validDynamicResourcePayload("hc_1"),
      resourceType: "HIGH_COURT",
      title: "Patna High Court",
      targetUrl: "https://patnahighcourt.gov.in/",
    })
  );
  await assertSucceeds(
    admin.collection("dynamic_resources").doc("judg_1").set({
      ...validDynamicResourcePayload("judg_1"),
      resourceType: "LATEST_JUDGEMENT",
      title: "SC Bail Guidelines 2026",
    })
  );
  await assertSucceeds(
    admin.collection("dynamic_resources").doc("svc_btn_1").set({
      ...validDynamicResourcePayload("svc_btn_1"),
      resourceType: "SERVICE_BUTTON",
      title: "Legal Aid Clinic",
    })
  );
});

test("Admin can publish & delete broadcast_notifications while non-admins can read only and cannot write", async () => {
  const admin = dbFor(
    testEnv.authenticatedContext("admin-1", {
      email: "consult.vakeeldesk@gmail.com",
      email_verified: true,
    })
  );
  const alice = dbFor(testEnv.authenticatedContext("user-alice", { email: "alice@example.com", email_verified: true }));
  const unauth = dbFor(testEnv.unauthenticatedContext());

  await assertSucceeds(admin.collection("broadcast_notifications").doc("notif_1").set(validBroadcastPayload("notif_1", "admin-1", "PARTNERS")));
  await assertSucceeds(admin.collection("broadcast_notifications").doc("notif_2").set(validBroadcastPayload("notif_2", "admin-1", "USERS")));

  await assertSucceeds(alice.collection("broadcast_notifications").get());
  await assertSucceeds(unauth.collection("broadcast_notifications").get());

  await assertFails(alice.collection("broadcast_notifications").doc("notif_3").set(validBroadcastPayload("notif_3", "user-alice", "ALL")));
  await assertFails(alice.collection("broadcast_notifications").doc("notif_1").delete());
  await assertFails(
    admin.collection("broadcast_notifications").doc("notif_bad_ts").set({
      ...validBroadcastPayload("notif_bad_ts", "admin-1", "ALL"),
      updatedAt: futureTimestamp(),
    })
  );

  await assertSucceeds(admin.collection("broadcast_notifications").doc("notif_1").delete());
});
