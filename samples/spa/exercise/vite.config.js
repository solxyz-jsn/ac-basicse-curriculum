import { fileURLToPath } from 'node:url'
import vue from '@vitejs/plugin-vue'

export default {
  plugins: [vue()],
  server: { proxy: { '/api': 'http://localhost:18100' } },
  build: { outDir: fileURLToPath(new URL('dist', import.meta.url)), emptyOutDir: true }
}
