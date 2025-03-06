<template>
  <div class="printer-control">
    <h1>3D Printer Controller</h1>
    <div class="step-control">
      <label for="move_distance">Step (mm): </label>
      <input id="move_distance" type="number" v-model.number="move_distance" step="0.1" min="0.1"/>
    </div>
    <div class="joystick-control">
      <div class="xy-joystick">
        <button @click="move('y-up')" class="up">▲</button>
        <button @click="move('x-down')" class="left">◀</button>
        <button @click="move('x-up')" class="right">▶</button>
        <button @click="move('y-down')" class="down">▼</button>
      </div>
      <div class="z-control">
        <button @click="move('z-down')" class="z-up">▲</button>
        <button @click="move('z-up')" class="z-down">▼</button>
      </div>
    </div>
    <div>
      <div class="absolute-control">
        <div class="position-control">
          <label for="position_x">X: </label>
          <input id="position_x" type="number" v-model.number="absPos.x" step="0.1" min="0.1" :precision="2"/>
        </div>
        <div class="position-control">
          <label for="position_y">Y: </label>
          <input id="position_y" type="number" v-model.number="absPos.y" step="0.1" min="0.1" :precision="2"/>
        </div>
        <div class="position-control">
          <label for="position_z">Z: </label>
          <input id="position_z" type="number" v-model.number="absPos.z" step="0.1" min="0.1"/>
        </div>
      </div>
      <button @click="absoluteMove">Переместить</button>
    </div>
    <div class="status">
      <h2>Current Position ({{ connectionStatus }})</h2>
      <p>X: {{ formatNumber(position.x) }}, Y: {{ formatNumber(position.y) }}, Z: {{ formatNumber(position.z) }}</p>
    </div>
  </div>
</template>

<script setup>
import {ref, reactive, onMounted, onBeforeUnmount} from 'vue';
import numeral from 'numeral';

const ws_protocol = window.location.protocol === 'https:' ? 'wss' : 'ws';
const back_host = window.location.hostname;
//const ws_port = window.location.port ? `:${window.location.port}` : '';
const back_port = '8080';

// 📦 Реактивные данные
const position = reactive({x: 0, y: 0, z: 0});
const absPos = reactive({x: 0, y: 0, z: 0});
const move_distance = ref(0.1);
const connectionStatus = ref('🔌 Подключение...'); // Статус подключения

let ws = null;
let reconnectAttempts = 0;
let baseReconnectInterval = 3000; // ⏱ Базовый интервал переподключения (3 секунды)
let maxReconnectInterval = 30000; // ⛔ Максимальный интервал (30 секунд)
let reconnectTimeout = null;

onMounted(() => {
  updatePos();
})

// 🚀 Функция для движения принтера
async function move(direction) {
  await fetch(`http://${back_host}:${back_port}/printer/move?direction=${direction}&distance=${move_distance.value}`, {
    method: 'POST'
  });
}

// 🚀 Функция для движения принтера
async function absoluteMove() {
  await fetch(`http://${back_host}:${back_port}/printer/absoluteMove?x=${absPos.x}&y=${absPos.y}&z=${absPos.z}`, {
    method: 'POST'
  });
}

async function updatePos() {
  await fetch(`http://${back_host}:${back_port}/printer/position`, {
    method: 'GET'
  });
}

// 🌐 Настройка WebSocket с экспоненциальным переподключением
function setupWebSocket() {
  console.log("🔌 Подключение к WebSocket...");
  connectionStatus.value = '🔌 🔄';

  ws = new WebSocket(`${ws_protocol}://${back_host}:${back_port}/ws`);

  ws.onopen = () => {
    console.log("✅ WebSocket подключен");
    connectionStatus.value = '✅';
    clearTimeout(reconnectTimeout); // Очистить таймер переподключения
    reconnectAttempts = 0; // Сбросить счётчик попыток после успешного подключения
  };

  ws.onmessage = (event) => {
    console.log("📨 Сообщение от сервера:", event.data);
    const pos = JSON.parse(event.data);
    position.x = pos.x;
    position.y = pos.y;
    position.z = pos.z;
  };

  ws.onerror = (error) => {
    console.error("❌ Ошибка WebSocket:", error);
    connectionStatus.value = '❌';
    ws.close(); // Закрыть соединение для триггера onclose
  };

  ws.onclose = (event) => {
    console.warn(`⚠️ WebSocket закрыт. Код: ${event.code}`);
    connectionStatus.value = `⚠️ 🔄`;
    attemptReconnect();
  };
}

// 🔄 Экспоненциальное переподключение
function attemptReconnect() {
  reconnectAttempts++;
  const delay = Math.min(baseReconnectInterval * Math.pow(2, reconnectAttempts), maxReconnectInterval);
  console.log(`🔄 Попытка переподключения #${reconnectAttempts} через ${delay / 1000} секунд...`);

  if (!reconnectTimeout) {
    reconnectTimeout = setTimeout(() => {
      setupWebSocket();
    }, delay);
  }
}

// 🔢 Форматирование числа
function formatNumber(val) {
  return numeral(val).format('0,0.00'); // Форматирование с двумя знаками после запятой
}

function formatValue(event) {
  const field = event.target.id;               // Определяем поле по id
  const value = parseFloat(event.target.value).toFixed(2);
  console.log(event);
  event.target.value = value;
  //form.value[field] = isNaN(value) ? 0 : value;
}

// ⚡ Подключение WebSocket при монтировании
onMounted(() => {
  setupWebSocket();
});

// 🧹 Очистка WebSocket при размонтировании компонента
onBeforeUnmount(() => {
  if (ws) {
    ws.close();
  }
  clearTimeout(reconnectTimeout);
});
</script>

<style scoped>
.printer-control {
  text-align: center;
  padding: 20px;
}

.joystick-control {
  display: flex;
  justify-content: center;
}

.xy-joystick {
  display: grid;
  grid-template-areas:
    ". up ."
    "left . right"
    ". down .";
  gap: 10px;
  justify-content: center;
  align-items: center;
  margin: 20px 0;
}

.xy-joystick button {
  width: 60px;
  height: 60px;
  font-size: 24px;
  cursor: pointer;
  border: 2px solid #333;
  background-color: #f0f0f0;
  border-radius: 8px;
  /* Центрирование текста */
  display: flex;
  align-items: center;
  justify-content: center;
}

.up {
  grid-area: up;
}

.down {
  grid-area: down;
}

.left {
  grid-area: left;
}

.right {
  grid-area: right;
}

.z-control {
  display: grid;
  grid-template-areas:
    ". up ."
    ". down .";
  justify-content: center;
  gap: 20px;
  margin: 10px 0;
}

.z-control button {
  padding: 10px 20px;
  font-size: 18px;
  cursor: pointer;
  border: 2px solid #333;
  background-color: #d0eaff;
  border-radius: 8px;
  /* Центрирование текста */
  display: flex;
  align-items: center;
  justify-content: center;
}

.z-up {
  grid-area: up;
}

.z-down {
  grid-area: down;
}

.status {
  margin-top: 20px;
  font-size: 18px;
}

.absolute-control {
  display: flex;
  align-items: center;
  justify-content: center;
  padding-bottom: 10px;
}

.position-control {
  padding: 0 5px;
}

.absolute-control input {
  width: 65px;
}

</style>
