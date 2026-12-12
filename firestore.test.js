import test from 'node:test';
import fs from 'node:fs';
import { createRequire } from 'node:module';

const require = createRequire(import.meta.url);
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require('@firebase/rules-unit-testing');
const rulesUnitRequire = createRequire('/usr/local/lib/node_modules/@firebase/rules-unit-testing/package.json');
const firebase = rulesUnitRequire('firebase/compat/app');
rulesUnitRequire('firebase/compat/firestore');

const PROJECT_ID = 'gen-lang-client-0077030426';
const RULES = fs.readFileSync('firestore.rules', 'utf8');
const serverTimestamp = () => firebase.firestore.FieldValue.serverTimestamp();

let testEnv;

test.before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules: RULES,
      host: '127.0.0.1',
      port: 8085,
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

test('unauthenticated users are denied access to user profiles and support tickets', async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection('users').doc('user_1').get());
  await assertFails(
    unauthDb.collection('users').doc('user_1').set({
      uid: 'user_1',
      displayName: 'Alex Rivera',
      handle: 'alex.zippo',
      email: 'alex@example.com',
      bio: 'Hello',
      avatarKey: 'drawable:cyber_studio',
      accountMode: 'new_user',
      securityVerified: true,
      ageVerified: true,
      birthYear: 2002,
      verifiedBadgeActive: false,
      verificationPlan: 'none',
      termsAccepted: true,
      termsVersion: '2026.1',
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    }),
  );
  await assertFails(unauthDb.collection('users').doc('user_1').collection('support_tickets').get());
  await assertFails(unauthDb.collection('public_junk').doc('doc_1').get());
});

test('owner can create and update user account with 14+ age check while under-14 and cross-user writes are denied', async () => {
  const ownerDb = testEnv.authenticatedContext('user_1', { email: 'alex@example.com' }).firestore();
  const otherDb = testEnv.authenticatedContext('user_2', { email: 'other@example.com' }).firestore();

  const userRef = ownerDb.collection('users').doc('user_1');
  await assertSucceeds(
    userRef.set({
      uid: 'user_1',
      displayName: 'Alex Rivera',
      handle: 'alex.zippo',
      email: 'alex@example.com',
      bio: 'Chasing neon reflections.',
      avatarKey: 'drawable:cyber_studio',
      accountMode: 'new_user',
      securityVerified: true,
      ageVerified: true,
      birthYear: 2005,
      verifiedBadgeActive: false,
      verificationPlan: 'none',
      termsAccepted: true,
      termsVersion: '2026.1',
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    }),
  );

  await assertSucceeds(userRef.get());
  await assertFails(otherDb.collection('users').doc('user_1').get());

  // Update bio and paid verification state cleanly
  await assertSucceeds(
    userRef.update({
      bio: 'Updated bio on Zippo',
      verifiedBadgeActive: true,
      verificationPlan: 'zippo_verified_monthly',
      updatedAt: serverTimestamp(),
    }),
  );

  // Under-14 birthYear (e.g. 2016 -> age 10 in 2026) MUST be denied
  await assertFails(
    otherDb.collection('users').doc('user_2').set({
      uid: 'user_2',
      displayName: 'Young User',
      handle: 'young.zippo',
      email: 'young@example.com',
      bio: '',
      avatarKey: 'drawable:cyber_studio',
      accountMode: 'new_user',
      securityVerified: true,
      ageVerified: true,
      birthYear: 2016,
      verifiedBadgeActive: false,
      verificationPlan: 'none',
      termsAccepted: true,
      termsVersion: '2026.1',
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    }),
  );
});

test('owner can submit and read support tickets with strict field validation', async () => {
  const ownerDb = testEnv.authenticatedContext('user_1', { email: 'alex@example.com' }).firestore();
  const otherDb = testEnv.authenticatedContext('user_2', { email: 'other@example.com' }).firestore();

  const ticketRef = ownerDb
    .collection('users')
    .doc('user_1')
    .collection('support_tickets')
    .doc('ticket_1');

  await assertSucceeds(
    ticketRef.set({
      userId: 'user_1',
      category: 'Account & Security',
      subject: 'Verify login notification',
      description: 'Checking that my two-step security alert log appears properly.',
      contactEmail: 'alex@example.com',
      status: 'open',
      createdAt: serverTimestamp(),
    }),
  );

  await assertSucceeds(
    ownerDb.collection('users').doc('user_1').collection('support_tickets').get(),
  );
  await assertFails(
    otherDb.collection('users').doc('user_1').collection('support_tickets').get(),
  );
});
