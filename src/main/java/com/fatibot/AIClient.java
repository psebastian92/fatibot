package com.fatibot;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.json.JSONArray;
import org.json.JSONObject;

public class AIClient {

	// ------ Groq ------
	private static final String GROQ_API_KEY = System.getenv("GROQ_API_KEY_FATIMA");
	private static final String GROQ_URL = "https://api.groq.com/openai/v1/chat/completions";
	private static final String GROQ_MODELO = "llama-3.3-70b-versatile";

	// ------ Mistral ------
	private static final String MISTRAL_API_KEY = System.getenv("MISTRAL_API_KEY_FATIMA");
	private static final String MISTRAL_URL = "https://api.mistral.ai/v1/chat/completions";
	private static final String MISTRAL_MODELO = "mistral-small-latest";

	// ----------------------------------------------------------
	// Método principal — intenta Groq, si falla usa Mistral
	// ----------------------------------------------------------
	public static String consultar(String contexto, String mensajeUsuario, JSONArray historial) {
		try {
			String respuesta = consultarMistral(contexto, mensajeUsuario, historial);
			System.out.println("IA usada: MISTRAL");
			return respuesta;
		} catch (RateLimitException e) {
			System.out.println("Mistral con rate limit, cambiando a Groq...");
			try {
				String respuesta = consultarGroq(contexto, mensajeUsuario, historial);
				System.out.println("IA usada: GROQ");
				return respuesta;
			} catch (Exception ex) {
				System.out.println("ERROR Groq: " + ex.getMessage());
				return "Lo siento, los asistentes están ocupados en este momento. Intentá en unos minutos.";
			}
		} catch (Exception e) {
			System.out.println("ERROR MISTRAL: " + e.getMessage());
			return "Lo siento, no pude conectarme con el asistente. Intentá de nuevo.";
		}
	}

	// ----------------------------------------------------------
	// Groq
	// ----------------------------------------------------------
	private static String consultarGroq(String contexto, String mensajeUsuario, JSONArray historial) throws Exception {

		JSONArray messages = armarMessages(contexto, mensajeUsuario, historial);

		JSONObject body = new JSONObject();
		body.put("model", GROQ_MODELO);
		body.put("max_tokens", 1000);
		body.put("messages", messages);

		HttpResponse<String> res = enviarRequest(GROQ_URL, body, "Authorization", "Bearer " + GROQ_API_KEY);

		JSONObject jsonRes = new JSONObject(res.body());

		// Detectar rate limit
		if (jsonRes.has("error")) {
			String errorMsg = jsonRes.getJSONObject("error").optString("message", "");
			if (errorMsg.contains("rate_limit") || errorMsg.contains("Rate limit")) {
				throw new RateLimitException("Groq rate limit: " + errorMsg);
			}
			throw new Exception("Error Groq: " + errorMsg);
		}

		// Saber tokens
		if (jsonRes.has("usage")) {
			JSONObject usage = jsonRes.getJSONObject("usage");
			System.out.println("GROQ tokens — input: " + usage.optInt("prompt_tokens") + " | output: "
					+ usage.optInt("completion_tokens") + " | total: " + usage.optInt("total_tokens"));
		}

		return jsonRes.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
	}

	// ----------------------------------------------------------
	// Mistral
	// ----------------------------------------------------------
	private static String consultarMistral(String contexto, String mensajeUsuario, JSONArray historial)
			throws Exception {

		JSONArray messages = armarMessages(contexto, mensajeUsuario, historial);

		JSONObject body = new JSONObject();
		body.put("model", MISTRAL_MODELO);
		body.put("max_tokens", 1000);
		body.put("messages", messages);

		HttpResponse<String> res = enviarRequest(MISTRAL_URL, body, "Authorization", "Bearer " + MISTRAL_API_KEY);

		JSONObject jsonRes = new JSONObject(res.body());

		if (jsonRes.has("error")) {
		    String errorMsg = jsonRes.getJSONObject("error").optString("message", "");
		    if (errorMsg.contains("rate_limit") || errorMsg.contains("429")) {
		        throw new RateLimitException("Mistral rate limit: " + errorMsg);
		    }
		    throw new Exception("Error Mistral: " + errorMsg);
		}

		if (jsonRes.has("usage")) {
			JSONObject usage = jsonRes.getJSONObject("usage");
			System.out.println("MISTRAL tokens — input: " + usage.optInt("prompt_tokens") + " | output: "
					+ usage.optInt("completion_tokens") + " | total: " + usage.optInt("total_tokens"));
		}

		return jsonRes.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
	}

	// ----------------------------------------------------------
	// Armar array de mensajes (formato OpenAI — compatible con Groq y Mistral)
	// ----------------------------------------------------------
	private static JSONArray armarMessages(String contexto, String mensajeUsuario, JSONArray historial) {
		JSONArray messages = new JSONArray();

		// System
		JSONObject system = new JSONObject();
		system.put("role", "system");
		system.put("content", contexto);
		messages.put(system);

		// Historial
		if (historial != null) {
			for (int i = 0; i < historial.length(); i++) {
				try {
					messages.put(historial.getJSONObject(i));
				} catch (Exception e) {
					// ignorar mensajes malformados
				}
			}
		}

		// Mensaje actual
		JSONObject user = new JSONObject();
		user.put("role", "user");
		user.put("content", mensajeUsuario);
		messages.put(user);

		return messages;
	}

	// ----------------------------------------------------------
	// Enviar HTTP POST genérico
	// ----------------------------------------------------------
	private static HttpResponse<String> enviarRequest(String url, JSONObject body, String headerName,
			String headerValue) throws Exception {

		HttpClient client = HttpClient.newHttpClient();
		HttpRequest req = HttpRequest.newBuilder().uri(URI.create(url)).header("Content-Type", "application/json")
				.header(headerName, headerValue).POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();

		return client.send(req, HttpResponse.BodyHandlers.ofString());
	}

	// ----------------------------------------------------------
	// Excepción específica para rate limit
	// ----------------------------------------------------------
	static class RateLimitException extends Exception {
		public RateLimitException(String message) {
			super(message);
		}
	}
}