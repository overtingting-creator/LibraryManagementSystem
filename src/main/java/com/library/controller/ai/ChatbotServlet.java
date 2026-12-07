package com.library.controller.ai;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.library.model.User;
import com.library.service.ai.AIChatService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/api/chatbot")
public class ChatbotServlet extends HttpServlet {
    private final AIChatService aiChatService = new AIChatService();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        PrintWriter out = response.getWriter();
        JsonObject jsonResponse = new JsonObject();

        try {
            // Parse request
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = request.getReader().readLine()) != null) {
                sb.append(line);
            }

            JsonObject requestJson = gson.fromJson(sb.toString(), JsonObject.class);
            String question = requestJson.get("question").getAsString();
            String sessionId = requestJson.has("sessionId") ?
                    requestJson.get("sessionId").getAsString() : "default";

            // Get current user
            HttpSession session = request.getSession(false);
            User user = null;
            if (session != null) {
                user = (User) session.getAttribute("user");
            }

            // Process AI chat
            String answer = aiChatService.processChat(user, question, sessionId);

            // Build response
            jsonResponse.addProperty("success", true);
            jsonResponse.addProperty("answer", answer);
            jsonResponse.addProperty("timestamp", System.currentTimeMillis());

        } catch (Exception e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("error", "Internal server error");
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }

        out.print(gson.toJson(jsonResponse));
        out.flush();
    }
}