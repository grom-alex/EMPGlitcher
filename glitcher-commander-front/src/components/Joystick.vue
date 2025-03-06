<script setup>

</script>

<template>
  <div class="xy-joystick">
    <button @click="$emit('move', 'y', 0.01)">⬆️</button>
    <button disabled></button>
    <button @click="$emit('move', 'y', -0.01)">⬇️</button>
    <button @click="$emit('move', 'x', -0.01)">⬅️</button>
    <button @click="$emit('move', 'z', 0.01)">⬆️ Z</button>
    <button @click="$emit('move', 'x', 0.01)">➡️</button>
    <button disabled></button>
    <button @click="$emit('move', 'z', -0.01)">⬇️ Z</button>
    <button disabled></button>
  </div>
</template>

<style>
.xy-joystick {
  display: grid;
  grid-template-columns: repeat(3, 80px);
  gap: 10px;
  margin: 20px;
}
button {
  padding: 15px;
  font-size: 18px;
  cursor: pointer;
}
</style>