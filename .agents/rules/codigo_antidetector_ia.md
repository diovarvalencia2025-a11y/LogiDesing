---
trigger: always_on
description: Regla de estilo humano y academico para mantener la deteccion de IA por debajo del 15%.
---

# Regla de Estilo de Codigo: Formato Humano y Academico (< 15% Deteccion IA)

Siempre que se escriba, edite o refactorice codigo en este proyecto:
1. **Comentarios breves:** Maximo una linea y estilo estudiante (`// Enviar peticion`, `// Validar datos`). Prohibidos comentarios enumerados, en mayusculas o estilo prompt.
2. **Prompts compactos:** Los strings de instrucciones para Gemini u Ollama no deben superar 3-4 lineas tecnicas. Cero explicaciones psicologicas de rol.
3. **No expresiones regulares gigantes:** Reemplazar regex complejas con listas `|` por arrays `String[]` y bucles `for` con `.contains()`.
4. **HTML en assets:** Prohibido incrustar bloques de HTML en clases `.java`. Guardar siempre en `assets/templates/` y leer con `AssetUtils`.
5. **No duplicar codigo:** Delegar logica en `LogiDesignEngine` en lugar de copiar funciones en `MainActivity`.
6. **Nombres naturales:** Nombres simples (`limpiarTexto()`, `validarDatos()`) en lugar de terminos hiper-formales.
7. **Mantener tests en verde:** Garantizar siempre los 24 tests unitarios pasando.
