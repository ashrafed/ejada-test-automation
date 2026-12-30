package tests.apis;

import apis.ApiBase;
import apis.BooksApi;
import com.shaft.api.RestActions;
import com.shaft.driver.SHAFT;
import com.shaft.validation.Validations;
import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class BooksTest extends ApiBase {
    private BooksApi booksApi;

    @BeforeClass
    public void beforeClass() {
        booksApi = new BooksApi(api);
    }

    @Test
    @Description("GET /books returns books that have a name")
    public void getBooksReturnsBooks() {
        Response response = booksApi.getBooks();
        Validations.assertThat().response(response).jsonValue("$[0].name")
                .isNotNull()
                .perform();
    }

    @Test
    @Description("GET /books?type=fiction returns fiction books only")
    public void filterByFictionReturnsOnlyFictionBooks() {
        Response response = booksApi.getBooksByType("fiction");
        Validations.assertThat().response(response).extractedJsonValueAsList("$[*].type")
                .isEqualTo("fiction")
                .perform();
    }

    @Test
    @Description("GET /books?type=non-fiction returns non-fiction books only")
    public void filterByNonFictionReturnsOnlyNonFictionBooks() {
        Response response = booksApi.getBooksByType("non-fiction");
        Validations.assertThat().response(response).extractedJsonValueAsList("$[*].type")
                .isEqualTo("non-fiction")
                .perform();
    }

    @Test
    @Description("GET /books with a wrong type returns an error")
    public void filterByInvalidTypeReturnsError() {
        Response response = booksApi.getBooksByInvalidType("wrong_type");
        Validations.assertThat().response(response).jsonValue("error")
                .contains("Invalid value for query parameter 'type'")
                .perform();
    }

    @Test
    @Description("GET /books?limit=2 returns 2 books")
    public void limitReturnsRequestedNumberOfBooks() {
        Response response = booksApi.getBooksByLimit(2);
        int booksCount = RestActions.getResponseJSONValueAsList(response, "$[*].id").size();
        SHAFT.Validations.assertThat().number(booksCount)
                .isEqualTo(2)
                .perform();
    }

    @Test
    @Description("GET /books with a limit above 20 returns an error")
    public void limitAboveMaximumReturnsError() {
        Response response = booksApi.getBooksByInvalidLimit(21);
        Validations.assertThat().response(response).jsonValue("error")
                .contains("Invalid value for query parameter 'limit'")
                .perform();
    }


    @Test
    @Description("GET /books/1 returns the requested book")
    public void getBookReturnsRequestedBook() {
        Response response = booksApi.getBook(1);
        Validations.assertThat().response(response).jsonValue("id")
                .isEqualTo("1")
                .perform();
        Validations.assertThat().response(response).jsonValue("name")
                .isEqualTo("The Russian")
                .perform();
    }

    @Test
    @Description("GET /books/1 returns the book details")
    public void getBookReturnsBookDetails() {
        Response response = booksApi.getBook(1);
        Validations.assertThat().response(response).jsonValue("author")
                .isNotNull()
                .perform();
        Validations.assertThat().response(response).jsonValue("isbn")
                .isNotNull()
                .perform();
        Validations.assertThat().response(response).jsonValue("price")
                .isNotNull()
                .perform();
    }

    @Test
    @Description("GET /books/999 returns an error because the book does not exist")
    public void getNonExistingBookReturnsError() {
        Response response = booksApi.getNonExistingBook(999);
        Validations.assertThat().response(response).jsonValue("error")
                .contains("No book with id 999")
                .perform();
    }
}