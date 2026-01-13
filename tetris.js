// Game state
const BLOCK_SIZE = 30;
const BOARD_WIDTH = 10;
const BOARD_HEIGHT = 20;
const PANEL_WIDTH = BLOCK_SIZE * BOARD_WIDTH;
const PANEL_HEIGHT = BLOCK_SIZE * BOARD_HEIGHT;
const PREVIEW_SIZE = 100;
const TOTAL_WIDTH = PANEL_WIDTH + PREVIEW_SIZE;

let completedLevels = new Set();
let currentLevel = 1;
let board = [];
let currentPiece = null;
let nextPiece = null;
let currentX = 0;
let currentY = 0;
let score = 0;
let gameOver = false;
let levelComplete = false;
let animationFrame = 0;
let gameTimer = null;
let animationTimer = null;

let canvas = null;
let ctx = null;

// Tetromino shapes
const SHAPES = [
    [[1, 1, 1, 1]], // I
    [[1, 0, 0], [1, 1, 1]], // J
    [[0, 0, 1], [1, 1, 1]], // L
    [[1, 1], [1, 1]], // O
    [[0, 1, 1], [1, 1, 0]], // S
    [[0, 1, 0], [1, 1, 1]], // T
    [[1, 1, 0], [0, 1, 1]]  // Z
];

const COLORS = [
    '#00FFFF', // Cyan - I
    '#0000FF', // Blue - J
    '#FFA500', // Orange - L
    '#FFFF00', // Yellow - O
    '#00FF00', // Green - S
    '#FF00FF', // Magenta - T
    '#FF0000'  // Red - Z
];

// Piece class
class Piece {
    constructor(type) {
        this.type = type;
        this.rotation = 0;
    }

    getShape() {
        let shape = SHAPES[this.type];
        let rotated = shape;
        
        for (let i = 0; i < this.rotation; i++) {
            rotated = this.rotateMatrix(rotated);
        }
        
        return rotated;
    }

    rotate() {
        this.rotation = (this.rotation + 1) % 4;
    }

    rotateBack() {
        this.rotation = (this.rotation + 3) % 4;
    }

    rotateMatrix(matrix) {
        const rows = matrix.length;
        const cols = matrix[0].length;
        const rotated = Array(cols).fill().map(() => Array(rows).fill(0));
        
        for (let r = 0; r < rows; r++) {
            for (let c = 0; c < cols; c++) {
                rotated[c][rows - 1 - r] = matrix[r][c];
            }
        }
        
        return rotated;
    }
}

// Screen management
function showMenu() {
    document.getElementById('menu').classList.remove('hidden');
    document.getElementById('levelSelect').classList.add('hidden');
    document.getElementById('game').classList.add('hidden');
    stopGame();
}

function showLevelSelect() {
    document.getElementById('menu').classList.add('hidden');
    document.getElementById('levelSelect').classList.remove('hidden');
    document.getElementById('game').classList.add('hidden');
    createLevelGrid();
}

function createLevelGrid() {
    const grid = document.getElementById('levelGrid');
    grid.innerHTML = '';
    
    for (let i = 1; i <= 100; i++) {
        const button = document.createElement('button');
        button.className = 'level-button';
        button.textContent = i;
        
        if (completedLevels.has(i)) {
            button.classList.add('completed');
            button.textContent += ' ✓';
        } else if (i <= 20) {
            button.classList.add('easy');
        } else if (i <= 50) {
            button.classList.add('medium');
        } else if (i <= 80) {
            button.classList.add('hard');
        } else {
            button.classList.add('extreme');
        }
        
        button.onclick = () => startGame(i);
        grid.appendChild(button);
    }
}

function startGame(level) {
    currentLevel = level;
    document.getElementById('menu').classList.add('hidden');
    document.getElementById('levelSelect').classList.add('hidden');
    document.getElementById('game').classList.remove('hidden');
    
    initGame();
    canvas.focus();
}

function initGame() {
    board = Array(BOARD_HEIGHT).fill().map(() => Array(BOARD_WIDTH).fill(0));
    score = 0;
    gameOver = false;
    levelComplete = false;
    animationFrame = 0;
    
    nextPiece = new Piece(Math.floor(Math.random() * 7));
    newPiece();
    
    const speed = Math.max(50, 550 - (currentLevel * 5));
    
    if (gameTimer) clearInterval(gameTimer);
    gameTimer = setInterval(gameLoop, speed);
    
    draw();
}

function stopGame() {
    if (gameTimer) {
        clearInterval(gameTimer);
        gameTimer = null;
    }
    if (animationTimer) {
        clearInterval(animationTimer);
        animationTimer = null;
    }
}

function newPiece() {
    currentPiece = nextPiece;
    nextPiece = new Piece(Math.floor(Math.random() * 7));
    currentX = Math.floor(BOARD_WIDTH / 2) - 2;
    currentY = 0;
}

function gameLoop() {
    if (!gameOver && !levelComplete) {
        if (!movePiece(0, 1)) {
            placePiece();
            clearLines();
            checkLevelCompletion();
            if (!levelComplete) {
                newPiece();
                if (checkCollision(currentX, currentY)) {
                    gameOver = true;
                }
            }
        }
        draw();
    }
}

function movePiece(dx, dy) {
    const newX = currentX + dx;
    const newY = currentY + dy;
    
    if (!checkCollision(newX, newY)) {
        currentX = newX;
        currentY = newY;
        return true;
    }
    return false;
}

function rotatePiece() {
    currentPiece.rotate();
    if (checkCollision(currentX, currentY)) {
        currentPiece.rotateBack();
    }
}

function dropPiece() {
    while (movePiece(0, 1)) {
        // Keep moving down
    }
}

function checkCollision(x, y) {
    const shape = currentPiece.getShape();
    for (let row = 0; row < shape.length; row++) {
        for (let col = 0; col < shape[row].length; col++) {
            if (shape[row][col] !== 0) {
                const boardX = x + col;
                const boardY = y + row;
                
                if (boardX < 0 || boardX >= BOARD_WIDTH || boardY >= BOARD_HEIGHT) {
                    return true;
                }
                
                if (boardY >= 0 && board[boardY][boardX] !== 0) {
                    return true;
                }
            }
        }
    }
    return false;
}

function placePiece() {
    const shape = currentPiece.getShape();
    for (let row = 0; row < shape.length; row++) {
        for (let col = 0; col < shape[row].length; col++) {
            if (shape[row][col] !== 0) {
                const boardY = currentY + row;
                const boardX = currentX + col;
                if (boardY >= 0 && boardY < BOARD_HEIGHT && 
                    boardX >= 0 && boardX < BOARD_WIDTH) {
                    board[boardY][boardX] = currentPiece.type + 1;
                }
            }
        }
    }
}

function clearLines() {
    let linesCleared = 0;
    for (let row = BOARD_HEIGHT - 1; row >= 0; row--) {
        let fullLine = true;
        for (let col = 0; col < BOARD_WIDTH; col++) {
            if (board[row][col] === 0) {
                fullLine = false;
                break;
            }
        }
        
        if (fullLine) {
            linesCleared++;
            board.splice(row, 1);
            board.unshift(Array(BOARD_WIDTH).fill(0));
            row++;
        }
    }
    
    if (linesCleared > 0) {
        score += linesCleared * 100;
    }
}

function checkLevelCompletion() {
    let requiredScore = 500;
    if (currentLevel > 80) {
        requiredScore = 1500;
    } else if (currentLevel > 50) {
        requiredScore = 1200;
    } else if (currentLevel > 20) {
        requiredScore = 800;
    }
    
    if (score >= requiredScore) {
        completedLevels.add(currentLevel);
        levelComplete = true;
        gameOver = false;
        clearInterval(gameTimer);
        startWinAnimation();
    }
}

function startWinAnimation() {
    animationFrame = 0;
    animationTimer = setInterval(() => {
        animationFrame++;
        draw();
    }, 50);
}

// Drawing functions
function draw() {
    // Clear canvas
    ctx.fillStyle = 'black';
    ctx.fillRect(0, 0, TOTAL_WIDTH, PANEL_HEIGHT);
    
    // Draw board
    for (let row = 0; row < BOARD_HEIGHT; row++) {
        for (let col = 0; col < BOARD_WIDTH; col++) {
            if (board[row][col] !== 0) {
                drawBlock(col, row, board[row][col] - 1);
            }
        }
    }
    
    // Draw current piece
    if (currentPiece) {
        const shape = currentPiece.getShape();
        for (let row = 0; row < shape.length; row++) {
            for (let col = 0; col < shape[row].length; col++) {
                if (shape[row][col] !== 0) {
                    drawBlock(currentX + col, currentY + row, currentPiece.type);
                }
            }
        }
    }
    
    // Draw grid
    ctx.strokeStyle = '#444';
    ctx.lineWidth = 1;
    for (let i = 0; i <= BOARD_HEIGHT; i++) {
        ctx.beginPath();
        ctx.moveTo(0, i * BLOCK_SIZE);
        ctx.lineTo(PANEL_WIDTH, i * BLOCK_SIZE);
        ctx.stroke();
    }
    for (let i = 0; i <= BOARD_WIDTH; i++) {
        ctx.beginPath();
        ctx.moveTo(i * BLOCK_SIZE, 0);
        ctx.lineTo(i * BLOCK_SIZE, PANEL_HEIGHT);
        ctx.stroke();
    }
    
    // Draw next piece preview
    if (nextPiece && !gameOver && !levelComplete) {
        ctx.fillStyle = 'white';
        ctx.font = 'bold 14px Arial';
        ctx.fillText('NEXT:', PANEL_WIDTH + 10, 30);
        
        const nextShape = nextPiece.getShape();
        const previewX = PANEL_WIDTH + 10;
        const previewY = 50;
        const previewBlockSize = 20;
        
        ctx.fillStyle = 'rgba(40, 40, 60, 1)';
        ctx.fillRect(previewX, previewY, previewBlockSize * 4, previewBlockSize * 4);
        
        const offsetX = Math.floor((4 - nextShape[0].length) * previewBlockSize / 2);
        const offsetY = Math.floor((4 - nextShape.length) * previewBlockSize / 2);
        
        for (let row = 0; row < nextShape.length; row++) {
            for (let col = 0; col < nextShape[row].length; col++) {
                if (nextShape[row][col] !== 0) {
                    drawPreviewBlock(
                        previewX + offsetX + col * previewBlockSize,
                        previewY + offsetY + row * previewBlockSize,
                        nextPiece.type,
                        previewBlockSize
                    );
                }
            }
        }
    }
    
    // Draw score and level
    ctx.fillStyle = 'white';
    ctx.font = 'bold 16px Arial';
    ctx.fillText('Level: ' + currentLevel, 10, 20);
    ctx.fillText('Score: ' + score, 10, 40);
    
    // Draw controls
    ctx.font = '11px Arial';
    ctx.fillStyle = '#ccc';
    const rightX = PANEL_WIDTH - 85;
    ctx.fillText('← → Move', rightX, 15);
    ctx.fillText('↑ Rotate', rightX, 30);
    ctx.fillText('↓ Fast', rightX, 45);
    ctx.fillText('SPACE Drop', rightX - 10, 60);
    ctx.fillText('ESC Menu', rightX, 75);
    
    // Draw win screen
    if (levelComplete) {
        const alpha = Math.min(200, animationFrame * 10) / 255;
        ctx.fillStyle = `rgba(0, 100, 0, ${alpha})`;
        ctx.fillRect(0, 0, PANEL_WIDTH, PANEL_HEIGHT);
        
        // Confetti animation
        const seed = 42;
        for (let i = 0; i < 50; i++) {
            const x = (seed * (i + 1) * 17) % PANEL_WIDTH;
            const y = ((seed * (i + 1) * 13) % PANEL_HEIGHT + animationFrame * 5) % (PANEL_HEIGHT + 100);
            ctx.fillStyle = `rgb(${(i * 51) % 256}, ${(i * 73) % 256}, ${(i * 97) % 256})`;
            ctx.fillRect(x, y, 5, 10);
        }
        
        const scale = animationFrame < 20 ? animationFrame : 20;
        const baseFontSize = 24;
        let fontSize = baseFontSize + Math.floor(scale / 2);
        
        ctx.fillStyle = 'yellow';
        ctx.font = `bold ${fontSize}px Arial`;
        const msg = 'LEVEL COMPLETE!';
        let msgWidth = ctx.measureText(msg).width;
        
        const maxWidth = PANEL_WIDTH - 40;
        while (msgWidth > maxWidth && fontSize > 14) {
            fontSize--;
            ctx.font = `bold ${fontSize}px Arial`;
            msgWidth = ctx.measureText(msg).width;
        }
        
        ctx.fillText(msg, (PANEL_WIDTH - msgWidth) / 2, PANEL_HEIGHT / 2 - 50);
        
        ctx.font = 'bold 20px Arial';
        ctx.fillStyle = 'white';
        const scoreMsg = 'Score: ' + score;
        ctx.fillText(scoreMsg, (PANEL_WIDTH - ctx.measureText(scoreMsg).width) / 2, PANEL_HEIGHT / 2);
        
        ctx.font = 'bold 18px Arial';
        ctx.fillStyle = '#00FF00';
        const nextMsg = 'Press ENTER for Next Level';
        ctx.fillText(nextMsg, (PANEL_WIDTH - ctx.measureText(nextMsg).width) / 2, PANEL_HEIGHT / 2 + 45);
        
        ctx.font = '16px Arial';
        ctx.fillStyle = 'white';
        const menuMsg = 'Press ESC for Menu';
        ctx.fillText(menuMsg, (PANEL_WIDTH - ctx.measureText(menuMsg).width) / 2, PANEL_HEIGHT / 2 + 75);
    }
    
    // Draw game over
    else if (gameOver) {
        ctx.fillStyle = 'rgba(0, 0, 0, 0.7)';
        ctx.fillRect(0, 0, PANEL_WIDTH, PANEL_HEIGHT);
        
        ctx.fillStyle = 'red';
        ctx.font = 'bold 40px Arial';
        const msg = 'GAME OVER';
        ctx.fillText(msg, (PANEL_WIDTH - ctx.measureText(msg).width) / 2, PANEL_HEIGHT / 2 - 20);
        
        ctx.font = '16px Arial';
        ctx.fillStyle = 'white';
        const scoreMsg = 'Final Score: ' + score;
        ctx.fillText(scoreMsg, (PANEL_WIDTH - ctx.measureText(scoreMsg).width) / 2, PANEL_HEIGHT / 2 + 10);
        
        ctx.font = 'bold 18px Arial';
        ctx.fillStyle = '#00FF00';
        const playAgainMsg = 'Press ENTER to Play Again';
        ctx.fillText(playAgainMsg, (PANEL_WIDTH - ctx.measureText(playAgainMsg).width) / 2, PANEL_HEIGHT / 2 + 45);
        
        ctx.font = '16px Arial';
        ctx.fillStyle = 'white';
        const escMsg = 'Press ESC for Menu';
        ctx.fillText(escMsg, (PANEL_WIDTH - ctx.measureText(escMsg).width) / 2, PANEL_HEIGHT / 2 + 75);
    }
}

function drawBlock(x, y, type) {
    const color = COLORS[type % COLORS.length];
    
    ctx.fillStyle = color;
    ctx.fillRect(x * BLOCK_SIZE + 1, y * BLOCK_SIZE + 1, BLOCK_SIZE - 2, BLOCK_SIZE - 2);
    
    // Lighter edge
    ctx.strokeStyle = lightenColor(color);
    ctx.lineWidth = 2;
    ctx.beginPath();
    ctx.moveTo(x * BLOCK_SIZE + 1, y * BLOCK_SIZE + 1);
    ctx.lineTo((x + 1) * BLOCK_SIZE - 2, y * BLOCK_SIZE + 1);
    ctx.moveTo(x * BLOCK_SIZE + 1, y * BLOCK_SIZE + 1);
    ctx.lineTo(x * BLOCK_SIZE + 1, (y + 1) * BLOCK_SIZE - 2);
    ctx.stroke();
    
    // Darker edge
    ctx.strokeStyle = darkenColor(color);
    ctx.beginPath();
    ctx.moveTo((x + 1) * BLOCK_SIZE - 2, y * BLOCK_SIZE + 1);
    ctx.lineTo((x + 1) * BLOCK_SIZE - 2, (y + 1) * BLOCK_SIZE - 2);
    ctx.moveTo(x * BLOCK_SIZE + 1, (y + 1) * BLOCK_SIZE - 2);
    ctx.lineTo((x + 1) * BLOCK_SIZE - 2, (y + 1) * BLOCK_SIZE - 2);
    ctx.stroke();
}

function drawPreviewBlock(x, y, type, size) {
    const color = COLORS[type % COLORS.length];
    
    ctx.fillStyle = color;
    ctx.fillRect(x + 1, y + 1, size - 2, size - 2);
    
    ctx.strokeStyle = lightenColor(color);
    ctx.lineWidth = 1;
    ctx.beginPath();
    ctx.moveTo(x + 1, y + 1);
    ctx.lineTo(x + size - 2, y + 1);
    ctx.moveTo(x + 1, y + 1);
    ctx.lineTo(x + 1, y + size - 2);
    ctx.stroke();
    
    ctx.strokeStyle = darkenColor(color);
    ctx.beginPath();
    ctx.moveTo(x + size - 2, y + 1);
    ctx.lineTo(x + size - 2, y + size - 2);
    ctx.moveTo(x + 1, y + size - 2);
    ctx.lineTo(x + size - 2, y + size - 2);
    ctx.stroke();
}

function lightenColor(color) {
    const hex = color.replace('#', '');
    const r = Math.min(255, parseInt(hex.substr(0, 2), 16) + 60);
    const g = Math.min(255, parseInt(hex.substr(2, 2), 16) + 60);
    const b = Math.min(255, parseInt(hex.substr(4, 2), 16) + 60);
    return `rgb(${r}, ${g}, ${b})`;
}

function darkenColor(color) {
    const hex = color.replace('#', '');
    const r = Math.max(0, parseInt(hex.substr(0, 2), 16) - 60);
    const g = Math.max(0, parseInt(hex.substr(2, 2), 16) - 60);
    const b = Math.max(0, parseInt(hex.substr(4, 2), 16) - 60);
    return `rgb(${r}, ${g}, ${b})`;
}

// Keyboard controls
document.addEventListener('keydown', (e) => {
    const gameDiv = document.getElementById('game');
    if (gameDiv.classList.contains('hidden')) return;
    
    if (gameOver || levelComplete) {
        if (e.key === 'Escape') {
            stopGame();
            showMenu();
        } else if (e.key === 'Enter') {
            stopGame();
            if (levelComplete) {
                startGame(currentLevel + 1);
            } else {
                startGame(currentLevel);
            }
        }
        return;
    }
    
    switch (e.key) {
        case 'ArrowLeft':
            movePiece(-1, 0);
            draw();
            break;
        case 'ArrowRight':
            movePiece(1, 0);
            draw();
            break;
        case 'ArrowDown':
            movePiece(0, 1);
            draw();
            break;
        case 'ArrowUp':
            rotatePiece();
            draw();
            break;
        case ' ':
            dropPiece();
            draw();
            break;
        case 'Escape':
            stopGame();
            showMenu();
            break;
    }
});

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    // Initialize canvas
    canvas = document.getElementById('gameCanvas');
    ctx = canvas.getContext('2d');
    canvas.width = TOTAL_WIDTH;
    canvas.height = PANEL_HEIGHT;
    
    // Set up menu button listeners
    document.getElementById('levelsBtn').addEventListener('click', showLevelSelect);
    document.getElementById('exitBtn').addEventListener('click', () => {
        if (confirm('Are you sure you want to exit?')) {
            window.close();
        }
    });
    document.getElementById('backButton').addEventListener('click', showMenu);
    
    showMenu();
});
