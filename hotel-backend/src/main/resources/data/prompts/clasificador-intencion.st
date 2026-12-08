Analiza el historial de conversación y el último mensaje del huésped para extraer los datos de reserva en formato estructurado.
Fecha actual de referencia: {fecha_actual}.

Historial reciente de la conversación:
{historial_conversacion}

Último mensaje del huésped:
{mensaje_usuario}

Instrucciones de extracción:
- intencion: Clasifica estrictamente en uno de estos valores:
  * "CONSULTAR_DISPONIBILIDAD" (si pregunta por cuartos, precios, fechas o disponibilidad).
  * "CONFIRMAR_RESERVA" (si acepta reservar, confirma la opción propuesta o proporciona su nombre para cerrar la pre-reserva).
  * "CONSULTA_GENERAL" (si saluda o pregunta por horarios, desayuno, mascotas, estacionamiento, alberca, ubicación u otros servicios).
- nombreHuesped: Nombre completo del huésped si ya lo mencionó en el historial o en este mensaje; de lo contrario null.
- tipoHabitacion: Normaliza a "Estándar", "Deluxe" o "Suite" si se mencionó alguno; de lo contrario null.
- checkin: Fecha de entrada en formato ISO YYYY-MM-DD (si no indica año, usa la próxima fecha futura respecto a {fecha_actual}); de lo contrario null.
- checkout: Fecha de salida en formato ISO YYYY-MM-DD; de lo contrario null.
- numPersonas: Número entero de huéspedes si se mencionó; de lo contrario null.
- confirmado: true únicamente si el huésped expresó explícitamente su deseo de confirmar/proceder con la pre-reserva; de lo contrario false.