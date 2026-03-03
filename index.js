const express = require('express');
const path = require('path');
const app = express();

// Use the port provided by your hosting environment or default to 3000
const PORT = process.env.PORT || 3000;

/**
 * SERVING STATIC FILES
 * This line tells Node.js to look into the 'public' folder 
 * for your index.html, CSS, and images.
 */
app.use(express.static(path.join(__dirname, 'public')));

/**
 * MAIN ROUTE
 * When you go to http://localhost:3000, this sends 
 * your Admin Dashboard file to the browser.
 */
app.get('/', (req, res) => {
    res.sendFile(path.join(__dirname, 'public', 'login.html'));
});

/**
 * SERVER INITIALIZATION
 */
app.listen(PORT, () => {
    console.log('==============================================');
    console.log(`Pantal EcoWatch Admin Server is LIVE`);
    console.log(`URL: http://localhost:${PORT}`);
    console.log('==============================================');
});