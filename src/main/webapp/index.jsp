<%@ page contentType="text/html;charset=UTF-8" language="java"%>
<%
HttpSession sesionActiva = request.getSession(false);
if (sesionActiva != null && sesionActiva.getAttribute("usuario") != null) {
	request.getRequestDispatcher("/WEB-INF/vistas/chat.jsp").forward(request, response);
	return;
}
String error = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Fati — Instituto Fátima</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/login.css">
<link rel="icon" type="image/png"
	href="${pageContext.request.contextPath}/img/fati-favicon.png">
</head>
<body>

	<div class="login-wrapper">
		<div class="login-card">


			<!-- Contenido: header + form + aviso -->
			<div class="login-contenido">

				<div class="login-header">
					<img src="${pageContext.request.contextPath}/img/logo.png"
						alt="Logo Instituto Fátima" class="login-logo-small"> 
						<img
						src="${pageContext.request.contextPath}/img/fati-favicon.png"
						alt="Fati" class="login-fati-icon">

					<div class="login-texts">
						<h1 class="login-title">Fati</h1>
						<p class="login-sub">Asistente del Instituto Ntra. Sra. de
							Fátima</p>
					</div>
				</div>

				<%
				if (error != null) {
				%>
				<div class="login-error">
					<span>&#9888;</span>
					<%=error%>
				</div>
				<%
				}
				%>

				<form action="${pageContext.request.contextPath}/login"
					method="post" class="login-form">
					<div class="form-group">
						<label for="usuario">Usuario</label> <input type="text"
							id="usuario" name="usuario" placeholder="Ingresá tu usuario"
							autocomplete="username" required>
					</div>
					<div class="form-group">
						<label for="password">Contraseña</label> <input type="password"
							id="password" name="password" placeholder="Ingresá tu contraseña"
							autocomplete="current-password" required>
					</div>
					<button type="submit" class="login-btn">Ingresar</button>
				</form>

				<p class="login-aviso">Las consultas realizadas son registradas
					con fines de mejora del servicio.</p>

			</div>
			<!-- fin login-contenido -->

		</div>
		<!-- fin login-card -->
	</div>
	<!-- fin login-wrapper -->

</body>
</html>
