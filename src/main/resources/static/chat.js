// Anslut till WebSocket
let wsProtocol = location.protocol === "https:" ? "wss" : "ws";
let ws = new WebSocket(wsProtocol + "://" + location.host + "/chat");

const messagesDiv = document.getElementById("messages");
const input = document.getElementById("input");
const sendBtn = document.getElementById("send");

// När ett meddelande tas emot från servern
ws.onmessage = function (event) {
    const msg = document.createElement("div");
    msg.textContent = event.data;
    messagesDiv.appendChild(msg);
    messagesDiv.scrollTop = messagesDiv.scrollHeight;
};

// Skicka meddelande när man klickar på knappen
sendBtn.addEventListener("click", () => {
    if (input.value.trim() !== "") {
        ws.send(input.value.trim());
        input.value = "";
    }
});

// Skicka meddelande när man trycker Enter
input.addEventListener("keypress", (e) => {
    if (e.key === "Enter") {
        sendBtn.click();
    }
});
