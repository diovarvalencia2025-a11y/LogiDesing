# DIRECTRICES DE DESARROLLO DEL PROYECTO (LOGIDESIGN AI)

## 🛡️ REGLA OBLIGATORIA: MANTENER DETECCIÓN DE IA < 15% (ESTILO ESTUDIANTE / DOCUMENTACIÓN OFICIAL)

En todas las tareas, refactorizaciones, añadidos de código, resolución de bugs o implementación de pruebas en este proyecto, es OBLIGATORIO seguir estrictamente las siguientes pautas para evitar patrones estadísticos de IA:

### 1. Comentarios de Código (Estilo Humano / Académico)
* **Permitidos:** Comentarios cortos, concisos y directos de una sola línea (máximo 5-7 palabras).
  * Ejemplo: `// Configurar adaptador del RecyclerView`, `// Validar campos obligatorios`, `// Guardar registro en SQLite`.
* **Estrictamente Prohibidos:** Comentarios largos, enumeraciones estructuradas, títulos en mayúsculas estilo manual de laboratorio o prompts:
  * ❌ `// 1. Instruccion del Sistema: Libertad conversacional...`
  * ❌ `// CASO 1: Procesamiento secuencial inteligente...`
  * ❌ `// REGLAS CRITICAS ANTI-DUPLICADOS:`

### 2. Prompts de LLM en Código Java (GeminiService / OllamaService)
* Los textos de system prompt deben mantenerse siempre técnicos, breves y compactos (máximo 2 a 4 líneas).
* Nunca incluir párrafos extensos de psicología de rol ("habla con calidez humana", "sé empático"), ni guiones de conversación infinitos.
* La instrucción debe limitarse a qué datos recopilar y la etiqueta técnica final `[LOGIDESIGN_WEB_READY:...]`.

### 3. Expresiones Regulares vs Estructuras Clásicas
* **Prohibido:** Regex kilométricas con decenas de palabras encadenadas por tuberías `|` (`ortodoncia|cirugia|implante|asado|reforma|fontaneria...`).
* **Obligatorio:** Utilizar la solución típica de clase y Stack Overflow: arreglos de `String[]` y bucles tradicionales `for` con `.contains()`.
* Para formatos conocidos (teléfonos, URLs), preferir clases nativas de Android como `android.util.Patterns.PHONE`.

### 4. Separación de Código Web (HTML / CSS / Tailwind)
* **Nunca** incrustar bloques de cientos de líneas de HTML/Tailwind dentro de clases Java.
* Cualquier plantilla web o bloque visual debe residir como archivo independiente en `app/src/main/assets/templates/` y ser leído con `AssetUtils.leerAsset(context, ...)`.

### 5. Arquitectura Limpia y Cero Duplicación (POO)
* No duplicar métodos entre `MainActivity` y las clases de lógica (`LogiDesignEngine`).
* Las Activities solo gestionan la interfaz gráfica y delegan la lógica de negocio en la clase correspondiente.

### 6. Nomenclatura Natural
* Usar nombres de métodos y variables sencillos y directos: `limpiarTexto()`, `validarDatos()`, `procesarLineas()`, `obtenerTelefono()`.
* Evitar nombres hiper-sintéticos como `extraerDatosRiguroso()`, `aplicarFiltroAntiDuplicados()`.

### 7. Integridad y Pruebas
* Ningún cambio debe romper las pruebas unitarias existentes (24/24 tests en verde).
* Mantener la compilación limpia sin advertencias críticas.
