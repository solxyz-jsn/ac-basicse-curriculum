import { fileURLToPath } from 'node:url'
import vue from '@vitejs/plugin-vue'

const at = (p) => fileURLToPath(new URL(p, import.meta.url))

// #region config
export default {
  root: at('.'),
  plugins: [vue()],
  server: {
    // 開発のとき、/api への通信を本物の API(Spring Boot なら 8080 番)へ渡す
    proxy: { '/api': process.env.API ?? 'http://localhost:18099' }
  },
  build: {
    outDir: at('dist'),
    emptyOutDir: true,
    rollupOptions: { input: ['index.html', 'lab/01/index.html', 'lab/02/index.html', 'lab/04/index.html'].map(at) }
  }
}
// #endregion config
