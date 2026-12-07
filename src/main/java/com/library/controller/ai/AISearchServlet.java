package com.library.controller.ai;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.library.model.Book;
import com.library.service.ai.AISearchService;
import com.library.service.ai.AISearchService.SearchResult;
import com.library.service.ai.AISearchService.SearchResultItem;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/api/ai-search")
public class AISearchServlet extends HttpServlet {
    private final AISearchService aiSearchService = new AISearchService();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        PrintWriter out = response.getWriter();
        JsonObject jsonResponse = new JsonObject();

        try {
            // Parse request body
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = request.getReader().readLine()) != null) {
                sb.append(line);
            }

            JsonObject requestJson = gson.fromJson(sb.toString(), JsonObject.class);
            String query = requestJson.get("query").getAsString();

            // Perform AI search
            SearchResult result = aiSearchService.search(query);

            // Build response
            jsonResponse.addProperty("success", result.isSuccess());
            jsonResponse.addProperty("message", result.getMessage());

            if (result.isSuccess() && result.getResults() != null) {
                JsonArray resultsArray = new JsonArray();

                for (SearchResultItem item : result.getResults()) {
                    JsonObject itemJson = new JsonObject();
                    Book book = item.getBook();

                    itemJson.addProperty("bookId", book.getId());
                    itemJson.addProperty("title", book.getTitle());
                    itemJson.addProperty("author", book.getAuthor());
                    itemJson.addProperty("relevanceScore", item.getRelevanceScore());
                    itemJson.addProperty("reason", item.getReason());
                    itemJson.addProperty("availableQuantity", book.getAvailableQuantity());

                    resultsArray.add(itemJson);
                }

                jsonResponse.add("results", resultsArray);
            }

        } catch (Exception e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Lỗi khi thực hiện tìm kiếm AI");
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }

        out.print(gson.toJson(jsonResponse));
        out.flush();
    }
}