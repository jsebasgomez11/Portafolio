/**
 * Aplicación Frontend para Gestión de Transacciones
 * Este archivo maneja la interfaz de usuario y comunicación con la API de transacciones
 */

// URL base de la API - punto de entrada para todas las operaciones
const API_URL = 'http://localhost:8080/api/transactions';

// ================ ELEMENTOS DEL DOM ================
// Referencias a los elementos HTML que serán manipulados dinámicamente

// Formulario y elementos de entrada
const transactionForm = document.getElementById('transactionForm');
const amountInput = document.getElementById('amount');
const amountError = document.getElementById('amountError');
const submitBtn = document.getElementById('submitBtn');
const resultDiv = document.getElementById('result');

// Tabla de transacciones
const transactionsTableBody = document.querySelector('#transactionsTable tbody');

// Botón de actualización
const refreshBtn = document.getElementById('refreshBtn');

// Elementos del Dashboard - métricas principales
const totalCountEl = document.getElementById('totalCount');      // Total de transacciones
const totalAmountEl = document.getElementById('totalAmount');    // Monto total acumulado
const totalCommissionEl = document.getElementById('totalCommission'); // Comisión total acumulada

// ================ VALIDACIÓN DEL FORMULARIO ================
/**
 * Sistema de validación reactiva que se activa en tiempo real
 * mientras el usuario escribe en el campo de monto
 */

// Configurar eventos de validación: input (tiempo real) y blur (al salir del campo)
amountInput.addEventListener('input', validateAmount);
amountInput.addEventListener('blur', validateAmount);

/**
 * Valida que el monto ingresado sea un número positivo
 * @returns {boolean} true si el monto es válido, false en caso contrario
 */
function validateAmount() {
    // Convertir el valor de texto a número decimal
    const value = parseFloat(amountInput.value);

    // Verificar condiciones de error:
    // 1. Campo vacío o nulo
    // 2. No es un número válido (NaN)
    // 3. Es menor o igual a cero
    if (!amountInput.value || isNaN(value) || value <= 0) {
        // Estado de error: aplicar estilos visuales
        amountInput.classList.add('invalid');        // Resaltar campo en rojo
        amountError.classList.remove('hidden');      // Mostrar mensaje de error
        submitBtn.disabled = true;                   // Deshabilitar envío
        submitBtn.style.opacity = '0.5';             // Reducir visibilidad
        submitBtn.style.cursor = 'not-allowed';      // Cambiar cursor
        return false;                                // Validación fallida
    } else {
        // Estado válido: restaurar apariencia normal
        amountInput.classList.remove('invalid');     // Quitar resaltado rojo
        amountError.classList.add('hidden');         // Ocultar mensaje de error
        submitBtn.disabled = false;                  // Habilitar envío
        submitBtn.style.opacity = '1';               // Visibilidad completa
        submitBtn.style.cursor = 'pointer';          // Cursor de clic
        return true;                                 // Validación exitosa
    }
}

// ================ MANEJO DEL FORMULARIO ================
/**
 * Maneja el envío del formulario para crear una nueva transacción
 * Usa fetch() para comunicación asíncrona con la API
 */
transactionForm.addEventListener('submit', async (e) => {
    e.preventDefault(); // Prevenir recarga de página por comportamiento predeterminado del formulario

    // Validar antes de proceder
    if (!validateAmount()) return;

    // Obtener el monto del campo de entrada
    const amount = parseFloat(amountInput.value);

    // ======== ESTADO DE CARGA - UI RESPONSIVA ========
    // Guardar texto original y mostrar estado de procesamiento
    const originalBtnText = submitBtn.textContent;
    submitBtn.textContent = 'Procesando...';
    submitBtn.disabled = true; // Prevenir múltiples envíos

    try {
        // ======== ENVÍO A LA API ========
        // await pausa la ejecución de la función hasta que la operación asíncrona termine y devuelva un resultado.
        const response = await fetch(API_URL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json' // Indicar que enviamos JSON
            },
            body: JSON.stringify({ amount: amount }) // Convertir objeto a JSON
        });

        // ======== MANEJO DE ERRORES HTTP ========
        // Verificar si la respuesta del servidor fue exitosa (código 2xx)
        if (!response.ok) {
            // Intentar obtener detalles del error del cuerpo de la respuesta
            const errorData = await response.json();
            throw new Error(errorData.message || 'Error al crear la transacción');
        }

        // ======== PROCESAMIENTO DE RESPUESTA EXITOSA ========
        const data = await response.json(); // Convertir respuesta JSON a objeto
        const comision = formatCurrency(data.commission); // Formatear comisión para mostrar

        // Mostrar mensaje de éxito al usuario
        showResult(`Transacción exitosa. Comisión calculada: ${comision}`, 'success');

        // Limpiar formulario para nueva entrada
        transactionForm.reset();

        // Restaurar estado del botón de envío
        submitBtn.disabled = false;
        submitBtn.style.opacity = '1';
        submitBtn.style.cursor = 'pointer';

        // Actualizar la tabla y dashboard con los datos más recientes
        fetchTransactions();

    } catch (error) {
        // ======== MANEJO DE ERRORES GENERALES ========
        // Mostrar mensaje de error al usuario
        showResult(error.message, 'error');
    } finally {
        // ======== LIMPIEZA FINAL ========
        // Restaurar texto original del botón sin importar éxito o error
        submitBtn.textContent = originalBtnText;
        submitBtn.disabled = false;
    }
});

// ================ BOTÓN DE ACTUALIZACIÓN ================
// Permitir actualización manual de la tabla y dashboard
refreshBtn.addEventListener('click', fetchTransactions);

// ================ FUNCIONES PRINCIPALES ================

/**
 * Obtiene todas las transacciones desde la API y actualiza la interfaz
 * Esta función se llama al:
 * 1. Cargar la página
 * 2. Crear una nueva transacción
 * 3. Hacer clic en el botón de actualizar
 */
async function fetchTransactions() {
    try {
        // Solicitud GET simple - obtiene todas las transacciones
        const response = await fetch(API_URL);
        if (!response.ok) throw new Error('Error al obtener transacciones');

        // Procesar respuesta JSON
        const transactions = await response.json();

        // Actualizar componentes de la interfaz
        renderTable(transactions);     // Tabla de transacciones
        updateDashboard(transactions); // Panel de métricas

    } catch (error) {
        // Manejo de errores de conexión o del servidor
        console.error('Error:', error); // Log para desarrolladores
        showResult('Error de conexión con el servidor', 'error'); // Mensaje al usuario
    }
}

/**
 * Calcula y actualiza las métricas del dashboard
 * @param {Array} transactions - Lista de objetos de transacción
 */
function updateDashboard(transactions) {
    // ======== CÁLCULO DE MÉTRICAS ========
    const totalCount = transactions.length; // Número total de transacciones

    // Suma de todos los montos usando reduce()
    const totalAmount = transactions.reduce((sum, t) => sum + t.amount, 0);

    // Suma de todas las comisiones usando reduce()
    const totalCommission = transactions.reduce((sum, t) => sum + t.commission, 0);

    // ======== ACTUALIZACIÓN DE UI ========
    totalCountEl.textContent = totalCount;
    totalAmountEl.textContent = formatCurrency(totalAmount);
    totalCommissionEl.textContent = formatCurrency(totalCommission);

    // ======== ANIMACIÓN DE FEEDBACK VISUAL ========
    // Pequeña animación para indicar actualización
    animateValue(totalCountEl);
}

/**
 * Efecto visual para indicar que un valor ha cambiado
 * @param {HTMLElement} element - Elemento a animar
 */
function animateValue(element) {
    element.style.transform = 'scale(1.1)'; // Aumentar tamaño 10%
    setTimeout(() => {
        element.style.transform = 'scale(1)'; // Volver al tamaño original
    }, 200); // Duración de 200ms
}

/**
 * Renderiza la tabla HTML con las transacciones
 * @param {Array} transactions - Lista de objetos de transacción
 */
function renderTable(transactions) {
    // Limpiar contenido actual de la tabla
    transactionsTableBody.innerHTML = '';

    // ======== CASO: SIN TRANSACCIONES ========
    if (transactions.length === 0) {
        transactionsTableBody.innerHTML = '<tr><td colspan="4" style="text-align: center;">No hay transacciones registradas</td></tr>';
        return; // Salir temprano
    }

    // ======== ORDENACIÓN ========
    // Ordenar transacciones por fecha descendente (más recientes primero)
    // Convertir strings de fecha a objetos Date para comparación
    transactions.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt));

    // ======== RENDERIZADO DE FILAS ========
    // Para cada transacción, crear una fila de tabla con sus datos
    transactions.forEach(t => {
        const row = document.createElement('tr'); // Crear elemento <tr>

        // Plantilla HTML con los datos de la transacción
        row.innerHTML = `
            <td>${t.id}</td>                               <!-- ID de transacción -->
            <td>${formatCurrency(t.amount)}</td>           <!-- Monto formateado -->
            <td>${formatCurrency(t.commission)}</td>       <!-- Comisión formateada -->
            <td>${formatDate(t.createdAt)}</td>            <!-- Fecha formateada -->
        `;

        // Añadir fila al cuerpo de la tabla
        transactionsTableBody.appendChild(row);
    });
}

// ================ FUNCIONES UTILITARIAS ================

/**
 * Muestra un mensaje temporal al usuario
 * @param {string} message - Texto del mensaje
 * @param {string} type - Tipo de mensaje: 'success' o 'error'
 */
function showResult(message, type) {
    resultDiv.textContent = message;           // Establecer texto
    resultDiv.className = `result ${type}`;    // Aplicar clases CSS según tipo
    resultDiv.classList.remove('hidden');      // Hacer visible

    // Ocultar automáticamente después de 5 segundos
    setTimeout(() => {
        resultDiv.classList.add('hidden');
    }, 5000);
}

/**
 * Formatea un número como moneda colombiana (COP)
 * @param {number} value - Valor numérico a formatear
 * @returns {string} Valor formateado como moneda (ej: "$1,234.56")
 */
function formatCurrency(value) {
    return new Intl.NumberFormat('es-CO', {
        style: 'currency',
        currency: 'COP'
    }).format(value);
}

/**
 * Formatea una cadena de fecha a formato local colombiano
 * @param {string} dateString - Cadena de fecha ISO
 * @returns {string} Fecha formateada (ej: "12/01/2024, 14:30:00")
 */
function formatDate(dateString) {
    return new Date(dateString).toLocaleString('es-CO');
}

// ================ INICIALIZACIÓN DE LA APLICACIÓN ================
/**
 * Código que se ejecuta cuando el DOM está completamente cargado
 * Inicializa el estado inicial de la aplicación
 */
document.addEventListener('DOMContentLoaded', () => {
    fetchTransactions();   // Cargar transacciones existentes
    validateAmount();      // Validar estado inicial del formulario
});