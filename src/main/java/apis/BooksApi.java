package apis;

import com.shaft.api.RestActions.ParametersType;
import com.shaft.driver.SHAFT;
import io.restassured.response.Response;

import java.util.Map;

public class BooksApi {
    private final SHAFT.API api;

    public BooksApi(SHAFT.API api) {
        this.api = api;
    }

    public Response getBooks() {
        return api.get(ApiBase.BOOKS_URL)
                .addHeader("Accept", "application/json")
                .setTargetStatusCode(200)
                .perform()
                .getResponse();
    }

    public Response getBooksByType(String type) {
        return getBooksWithParameter("type", type, 200);
    }

    public Response getBooksByInvalidType(String type) {
        return getBooksWithParameter("type", type, 400);
    }

    public Response getBooksByLimit(int limit) {
        return getBooksWithParameter("limit", limit, 200);
    }

    public Response getBooksByInvalidLimit(int limit) {
        return getBooksWithParameter("limit", limit, 400);
    }

    private Response getBooksWithParameter(String name, Object value, int expectedStatusCode) {
        return api.get(ApiBase.BOOKS_URL)
                .addHeader("Accept", "application/json")
                .setParameters(Map.of(name, value), ParametersType.QUERY)
                .setTargetStatusCode(expectedStatusCode)
                .perform()
                .getResponse();
    }



    public Response getBook(int bookId) {
        return getBookById(bookId, 200);
    }

    public Response getNonExistingBook(int bookId) {
        return getBookById(bookId, 404);
    }

    private Response getBookById(int bookId, int expectedStatusCode) {
        return api.get(ApiBase.BOOKS_URL + "/" + bookId)
                .addHeader("Accept", "application/json")
                .setTargetStatusCode(expectedStatusCode)
                .perform()
                .getResponse();
    }
}