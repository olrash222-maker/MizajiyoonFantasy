const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const admin = require("firebase-admin");

admin.initializeApp();

exports.sendLeagueBroadcast = onDocumentCreated("notifications/{docId}", async (event) => {
  const data = event.data?.data();
  if (!data) return;

  const title = (data.title || "فانتازي المزاجيين").toString().trim();
  const body = (data.body || "").toString().trim();
  if (!body) return;

  const message = {
    topic: "mizajiyoon_league",
    notification: {
      title,
      body,
    },
    data: {
      title,
      body,
    },
  };

  await admin.messaging().send(message);
});
