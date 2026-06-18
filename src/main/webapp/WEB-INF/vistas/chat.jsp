<%@ page contentType="text/html;charset=UTF-8" language="java"%>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Fati — Asistente del Instituto Fátima</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/chat.css">
<link rel="icon" type="image/png"
	href="${pageContext.request.contextPath}/img/fati-favicon.png">
</head>
<body>

	<div class="chat-wrapper">
		<div class="chat-header">
			<div class="chat-header-logo">
				<img src="${pageContext.request.contextPath}/img/fati-avatar.png"
					alt="Fati"
					onerror="this.style.display='none';this.nextElementSibling.style.display='flex'">
				<span class="logo-fallback">IF</span>
			</div>
			<div class="chat-header-info">
				<div class="chat-header-title">Fati</div>
				<div class="chat-header-sub">Asistente del Instituto Fátima</div>
			</div>
			<div class="chat-header-dot"></div>
		<button onclick="window.location='${pageContext.request.contextPath}/logout'" 
        class="logout-btn" title="Cerrar sesión">&#10006;</button>
		</div>

		<div class="chat-messages" id="messages">
			<div class="msg bot">
				<span class="msg-label">Fati</span>
				<div class="bubble">¡Hola! Soy Fati, el asistente del
					Instituto Nuestra Señora de Fátima. Podés preguntarme sobre
					materias, profesores y horarios del Técnico en Computación. ¿En qué
					te ayudo?</div>
				<div class="quick-replies">
					<button class="qr-btn" data-msg="¿Qué materias tiene 4to TC?">Materias
						4to TC</button>
					<button class="qr-btn" data-msg="¿Quién da Algoritmos?">Profe
						de Algoritmos</button>
					<button class="qr-btn" data-msg="¿Cuándo es POO?">Horario
						de POO</button>
				</div>
			</div>
		</div>

		<div class="chat-input-area">
			<textarea class="chat-input" id="userInput"
				placeholder="Escribí tu pregunta..." rows="1"></textarea>
			<button class="send-btn" id="sendBtn" title="Enviar">&#9658;</button>
		</div>
	</div>

	<script>
		const CONTEXT_PATH = "${pageContext.request.contextPath}";
	</script>
	<script src="${pageContext.request.contextPath}/js/chat.js"></script>

</body>
</html>
