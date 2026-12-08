const WebSocket = require('ws');
const express = require('express');
const http = require('http');

const PORT = process.env.PORT || 3001;
const app = express();
const server = http.createServer(app);

// WebSocket Server murni
const wss = new WebSocket.Server({
    server,
    path: '/'
});

// Simpan semua client yang terkoneksi
const clients = new Set();

wss.on('connection', (ws) => {
    clients.add(ws);
    console.log('Client connected. Total:', clients.size);

    ws.on('close', () => {
        clients.delete(ws);
        console.log('Client disconnected. Total:', clients.size);
    });

    ws.on('error', (err) => {
        console.error('WebSocket error:', err);
    });
});

function broadcastToClients(payload) {
    const message = JSON.stringify(payload);
    let sentCount = 0;

    for (const client of clients) {
        if (client.readyState === WebSocket.OPEN) {
            client.send(message);
            sentCount++;
        }
    }

    return sentCount;
}

app.use(express.json());

function handleNotify(req, res) {
    const body = req.body || {};
    const payload = {
        event: body.event || 'data:updated',
        data: body.data !== undefined ? body.data : body,
        source: body.source || 'php-application-tier',
        timestamp: body.timestamp || new Date().toISOString()
    };

    const sentCount = broadcastToClients(payload);
    res.status(200).json({
        status: 'ok',
        broadcastCount: sentCount,
        payload
    });
}

// Endpoint untuk PHP mengirim notifikasi (/broadcast sesuai Config.php, plus /notify)
app.post('/broadcast', handleNotify);
app.post('/notify', handleNotify);

server.listen(PORT, '127.0.0.1', () => {
    console.log(`WebSocket & Broadcast server berjalan di http://127.0.0.1:${PORT}`);
});