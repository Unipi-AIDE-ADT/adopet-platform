<script setup>
import welcomePhoto from '@/assets/images/welcome.jpg'
</script>

<template>
  <div class="split">
    <div class="photo">
      <img :src="welcomePhoto" alt="A dog and two cats on a red armchair" width="1600" height="900">
    </div>
    <div class="content"><slot /></div>
  </div>
</template>

<style scoped>
.split { display: grid; grid-template-columns: 1.05fr .95fr; min-height: calc(100vh - 3px); }
.photo { position: sticky; top: 0; height: calc(100vh - 3px); overflow: hidden; background: var(--photo); }
.photo img { position: absolute; inset: 0; width: 100%; height: 100%; object-fit: cover; object-position: center 28%; }
.content { padding: 3rem 2rem; width: 100%; max-width: 34rem; margin: auto; }
.content :deep(h1) { font-size: clamp(2.2rem, 4.5vw, 3.4rem); line-height: .98; margin: .3rem 0 .7rem; }

@media (max-width: 959px) {
  .split { grid-template-columns: minmax(0, 1fr); }
  .photo { position: relative; height: 14rem; }
}
@media (max-width: 720px) {
  .content { padding: 2rem 1.1rem 3rem; }
}
</style>
