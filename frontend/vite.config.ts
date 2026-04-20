import { defineConfig } from 'vite';
import { vaadin } from '@vaadin/vite-plugin';

export default defineConfig({
  plugins: vaadin(),
  server: {
    port: 3000,
  },
});
