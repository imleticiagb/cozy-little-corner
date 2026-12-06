# ADR 0006 — Capas do catálogo

- **Status**: aceita (2026-12-06)
- **Decisão**: imagens da galeria (Photo Picker, sem permissão de armazenamento) são reduzidas a
  1080 px e copiadas para `filesDir/covers/`. Links `http`/`https` são carregados pelo Coil 3 com
  cache em disco de 50 MB. A vinheta radial é aplicada em Compose (`VignetteImage`), valendo
  também para a ilustração substituta em grafite.
- **Consequência**: tráfego HTTP sem TLS é permitido só para leitura de imagens públicas.
