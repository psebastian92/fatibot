/* ============================================================
   Fati — Lógica del chat
   Instituto Ntra. Sra. de Fátima
   ============================================================ */

var mensajesDiv = document.getElementById('messages');
var inputArea = document.getElementById('userInput');
var sendBtn = document.getElementById('sendBtn');

var historial = [];

// ------ Deshabilitar botón de enviar ------
sendBtn.disabled = true;

// ------ Función para actualizar estado del botón ------
function actualizarBoton() {
    sendBtn.disabled = inputArea.value.trim() === '';
}

// ------ Autoajuste del textarea y estado del botón ------
inputArea.addEventListener('input', function() {
    this.style.height = 'auto';
    this.style.height = this.scrollHeight + 'px';
    actualizarBoton();
});

inputArea.addEventListener('keyup', function() {
    actualizarBoton();
});

inputArea.addEventListener('change', function() {
    actualizarBoton();
});

// ------ Enter para enviar, Shift+Enter para nueva línea ------
inputArea.addEventListener('keydown', function(e) {
    if (e.key === 'Enter' && !e.shiftKey) {
        e.preventDefault();
        enviarMensaje();
    }
});

// ------ Botón enviar ------
sendBtn.addEventListener('click', enviarMensaje);

sendBtn.addEventListener('touchend', function(e) {
    e.preventDefault();
    enviarMensaje();
});
// ------ Respuestas rápidas (delegación de eventos) ------
mensajesDiv.addEventListener('click', function(e) {
    if (e.target.classList.contains('qr-btn')) {
        enviarMensaje(e.target.dataset.msg);
    }
});

// ------ Agregar mensaje al chat ------
function agregarMensaje(texto, tipo) {
    var div = document.createElement('div');
    div.className = 'msg ' + tipo;
    var label = tipo === 'bot' ? 'Fati' : 'Vos';

    var contenido = tipo === 'bot' ? markdownAHtml(escapeHtml(texto)) : escapeHtml(texto);

    div.innerHTML =
        '<span class="msg-label">' + label + '</span>' +
        '<div class="bubble"></div>';

    mensajesDiv.appendChild(div);

    var bubble = div.querySelector('.bubble');

    if (tipo === 'bot') {
        typewriter(bubble, contenido, 15);
    } else {
        bubble.innerHTML = contenido;
        scrollAbajo();
    }
}

function typewriter(elemento, texto, velocidad) {
    var i = 0;
    var intervalo = setInterval(function() {
        if (i < texto.length) {
            elemento.innerHTML = texto.substring(0, i + 1);
            i++;
            scrollAbajo();
        } else {
            clearInterval(intervalo);
        }
    }, velocidad);
}

function markdownAHtml(texto) {
    return texto
        .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
        .replace(/\*(.*?)\*/g, '<em>$1</em>');
}

// ------ Animación de escritura ------
function mostrarTyping() {
    var div = document.createElement('div');
    div.className = 'msg bot';
    div.id = 'typing-indicator';
    div.innerHTML =
        '<span class="msg-label">Fati</span>' +
        '<div class="typing-bubble"><span></span><span></span><span></span></div>';
    mensajesDiv.appendChild(div);
    scrollAbajo();
}

function quitarTyping() {
    var t = document.getElementById('typing-indicator');
    if (t) t.remove();
}

// ------ Envío principal ------
function enviarMensaje(textoDirecto) {
    var texto = textoDirecto || inputArea.value.trim();
    if (!texto) return;

    inputArea.value = '';
    inputArea.style.height = 'auto';
    sendBtn.disabled = true;

    agregarMensaje(texto, 'user');
    mostrarTyping();

    fetch(CONTEXT_PATH + '/chat', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ mensaje: texto, historial: historial })
    })
        .then(function(res) {
            if (!res.ok) throw new Error('Error HTTP ' + res.status);
            return res.json();
        })
        .then(function(data) {
            historial.push({ role: "user", content: texto });
            historial.push({ role: "assistant", content: data.respuesta });
            quitarTyping();
            agregarMensaje(data.respuesta, 'bot');
        })
        .catch(function(err) {
            quitarTyping();
            agregarMensaje('Lo siento, hubo un error al conectarme. Intentá de nuevo.', 'bot');
            console.error('Error al contactar a Fati:', err);
        })
        .finally(function() {
            sendBtn.disabled = false;
            inputArea.focus();
        });
}

// ------ Utilidades ------
function scrollAbajo() {
    mensajesDiv.scrollTop = mensajesDiv.scrollHeight;
}

function escapeHtml(texto) {
    return texto
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/\n/g, '<br>');
}