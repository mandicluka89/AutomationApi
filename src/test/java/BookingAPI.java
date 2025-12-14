import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.Test;
import payload.BodyPayload;

import static io.restassured.RestAssured.enableLoggingOfRequestAndResponseIfValidationFails;
import static io.restassured.RestAssured.given;
import static payload.BodyPayload.*;

public class BookingAPI {

    private static final Logger log = LoggerFactory.getLogger(BookingAPI.class);

    @Test
    public void pingCheckTest(){
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
        given().log().all()
                .when()
                .get("/ping")
                .then().log().all()
                .assertThat().statusCode(201);
    }

    @Test
    public void getAllBookings(){
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
        given().log().all()
                .when()
                .get("/booking")
                .then().log().all()
                .assertThat().statusCode(200);
    }

    @Test
    public void createBooking(){
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
        given().log().all()
                .when()
                .header("Content-Type","application/json")
                .body("{\n" +
                "    \"firstname\" : \"QA\",\n" +
                "    \"lastname\" : \"Test\",\n" +
                "    \"totalprice\" : 99,\n" +
                "    \"depositpaid\" : false,\n" +
                "    \"bookingdates\" : {\n" +
                "        \"checkin\" : \"2022-01-01\",\n" +
                "        \"checkout\" : \"2023-01-01\"\n" +
                "    },\n" +
                "    \"additionalneeds\" : \"Dinner\"\n" +
                "}")
                .post("/booking")
                .then().log().all()
                .assertThat().statusCode(200);

    }
    @Test
    public void createBookingWithPayLoad(){
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
        given().log().all()
                .when()
                .header("Content-Type","application/json")
                .body(bookingPayload())
                .post("/booking")
                .then().log().all()
                .assertThat().statusCode(200);

    }

    @Test
    public void createBookingWithJson(){
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";

        String response =
        given().log().all()
                .when()
                .header("Content-Type","application/json")
                .body(bookingPayload())
                .post("/booking")
                .then().log().all()
                .assertThat().statusCode(200)
                .extract().response().asString();

        JsonPath  js = new JsonPath(response);
        String bookingId = js.getString("bookingid");
        String firstName = js.getString("booking.firstname");
        String lastName = js.getString("booking.lastname");
        int totalPrice = js.getInt("booking.totalprice");
        boolean depositPaid = js.getBoolean("booking.depositpaid");
        String checkInDate = js.getString("booking.bookingdates.checkin");
        String checkOutDate = js.getString("booking.bookingdates.checkout");
        String additionalNeeds = js.getString("booking.additionalneeds");

        Assert.assertFalse(bookingId.isEmpty());
        Assert.assertEquals(firstName,"QA");
        Assert.assertEquals(lastName,"Test");
        Assert.assertEquals(totalPrice,99);
        Assert.assertFalse(depositPaid);
        Assert.assertEquals(checkInDate,"2022-01-01");
        Assert.assertEquals(checkOutDate,"2023-01-01");
        Assert.assertEquals(additionalNeeds,"Dinner");

    }

    @Test
    public void readBooking(){
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";

        String responseCreateBooking =
        given().log().all()
                .header("Content-Type", "application/json")
                .body(BodyPayload.bookingPayload())
                .post("/booking")
                .then().log().all()
                .assertThat().statusCode(200)
                .extract().response().asString();

        JsonPath js = new JsonPath(responseCreateBooking);
        String bookingID = js.getString("bookingid");

        String responseGetBooking =
        given().log().all()
                .get("/booking/"+bookingID)
                .then().log().all()
                .assertThat().statusCode(200)
                .extract().response().asString();

        Assert.assertEquals(responseGetBooking, BodyPayload.bookingPayload());
    }

    @Test
    public void updateBooking() {
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
        String responseCreateBooking =
                given().log().all()
                        .header("Content-Type", "application/json")
                        .body(BodyPayload.bookingPayload())
                        .when()
                        .post("/booking")
                        .then().log().all()
                        .assertThat().statusCode(200)
                        .extract().response().asString();

        JsonPath js = new JsonPath(responseCreateBooking);
        String bookingID = js.getString("bookingid");

        String tokenResponse =
                given().log().all()
                        .header("Content-Type", "application/json")
                        .body(tokenBody())
                        .when()
                        .post("/auth")
                        .then().log().all()
                        .assertThat().statusCode(200)
                        .extract().response().asString();

        js = new JsonPath(tokenResponse);
        String token = js.getString("token");

        String responseUpdateBooking =
                given().log().all()
                        .header("Content-Type", "application/json")
                        .header("Cookie", "token="+token)
                        .body(updateBookingPayLoad())
                        .when()
                        .put("/booking/"+bookingID)
                        .then().log().all()
                        .assertThat().statusCode(200)
                        .extract().response().asString();

        js = new JsonPath(responseUpdateBooking);
        int totalPrice = js.getInt("totalprice");
        Assert.assertEquals(totalPrice,350);
        boolean depositpaid = js.getBoolean("depositpaid");
        Assert.assertTrue(depositpaid);
    }

    @Test
    public void partialUpdateBooking() {
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
        String responseCreateBooking =
                given().log().all()
                        .header("Content-Type", "application/json")
                        .body(BodyPayload.bookingPayload())
                        .when()
                        .post("/booking")
                        .then().log().all()
                        .assertThat().statusCode(200)
                        .extract().response().asString();

        JsonPath js = new JsonPath(responseCreateBooking);
        String bookingID = js.getString("bookingid");

        String tokenResponse =
                given().log().all()
                        .header("Content-Type", "application/json")
                        .body(tokenBody())
                        .when()
                        .post("/auth")
                        .then().log().all()
                        .assertThat().statusCode(200)
                        .extract().response().asString();

        js = new JsonPath(tokenResponse);
        String token = js.getString("token");

        String partialUpdateResponse =
                given().log().all()
                        .header("Content-Type", "application/json")
                        .header("Cookie","token="+token)
                        .body(BodyPayload.partalBody())
                        .when()
                        .patch("/booking/"+bookingID)
                        .then().log().all()
                        .assertThat().statusCode(200)
                        .extract().response().asString();

        js = new JsonPath(partialUpdateResponse);
        int totalprice = js.getInt("totalprice");
        Assert.assertEquals(totalprice,200);
    }

    @Test
    public void deleteBooking() {
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
        String responseCreateBooking =
                given().log().all()
                        .header("Content-Type", "application/json")
                        .body(BodyPayload.bookingPayload())
                        .when()
                        .post("/booking")
                        .then().log().all()
                        .assertThat().statusCode(200)
                        .extract().response().asString();

        JsonPath js = new JsonPath(responseCreateBooking);
        String bookingID = js.getString("bookingid");

        String tokenResponse =
                given().log().all()
                        .header("Content-Type", "application/json")
                        .body(tokenBody())
                        .when()
                        .post("/auth")
                        .then().log().all()
                        .assertThat().statusCode(200)
                        .extract().response().asString();

        js = new JsonPath(tokenResponse);
        String token = js.getString("token");

                given().log().all()
                        .header("Content-Type", "application/json")
                        .header("Cookie","token="+token)
                        .when()
                        .delete("/booking/"+bookingID)
                        .then().log().all()
                        .assertThat().statusCode(201);

    }

    @Test
    public void bookingTestEndToEnd(){
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";

        // Ping check

        given().log().all()
                .when()
                .get("/ping")
                .then().log().all()
                .assertThat().statusCode(201);

        // Get all bookings

        given().log().all()
                .when()
                .get("/booking")
                .then()
                .assertThat().statusCode(200);

        // Create booking

        String responseCreateBooking =
                given().log().all()
                        .when()
                        .header("Content-Type","application/json")
                        .body(bookingPayload())
                        .post("/booking")
                        .then().log().all()
                        .assertThat().statusCode(200)
                        .extract().response().asString();

        JsonPath  js = new JsonPath(responseCreateBooking);
        String bookingID = js.getString("bookingid");
        Assert.assertFalse(bookingID.isEmpty());

        // Get booking after Creation

        String responseGetBookingAfterCreation =
        given().log().all()
                .when()
                .get("/booking/"+bookingID)
                .then().log().all()
                .assertThat().statusCode(200)
                .extract().response().asString();

        js = new JsonPath(responseGetBookingAfterCreation);
        String firstName = js.getString("firstname");
        String lastName = js.getString("lastname");
        int totalPrice = js.getInt("totalprice");
        boolean depositPaid = js.getBoolean("depositpaid");
        String checkInDate = js.getString("bookingdates.checkin");
        String checkOutDate = js.getString("bookingdates.checkout");
        String additionalNeeds = js.getString("additionalneeds");

        Assert.assertEquals(firstName,"QA");
        Assert.assertEquals(lastName,"Test");
        Assert.assertEquals(totalPrice,99);
        Assert.assertFalse(depositPaid);
        Assert.assertEquals(checkInDate,"2022-01-01");
        Assert.assertEquals(checkOutDate,"2023-01-01");
        Assert.assertEquals(additionalNeeds,"Dinner");

        // Create token

        String tokenResponse =
                given().log().all()
                        .header("Content-Type", "application/json")
                        .body(tokenBody())
                        .when()
                        .post("/auth")
                        .then().log().all()
                        .assertThat().statusCode(200)
                        .extract().response().asString();

        js = new JsonPath(tokenResponse);
        String token = js.getString("token");

        // Update booking

        String responseUpdateBooking =
                given().log().all()
                        .header("Content-Type", "application/json")
                        .header("Cookie", "token="+token)
                        .body(updateBookingPayLoad())
                        .when()
                        .put("/booking/"+bookingID)
                        .then().log().all()
                        .assertThat().statusCode(200)
                        .extract().response().asString();

        js = new JsonPath(responseUpdateBooking);
        int totalPriceAfterUpdate = js.getInt("totalprice");
        Assert.assertEquals(totalPriceAfterUpdate,350);
        boolean depositpaidAfterUpdate = js.getBoolean("depositpaid");
        Assert.assertTrue(depositpaidAfterUpdate);

        // Partial update

        String partialUpdateResponse =
                given().log().all()
                        .header("Content-Type", "application/json")
                        .header("Cookie","token="+token)
                        .body(BodyPayload.partalBody())
                        .when()
                        .patch("/booking/"+bookingID)
                        .then().log().all()
                        .assertThat().statusCode(200)
                        .extract().response().asString();

        js = new JsonPath(partialUpdateResponse);
        int totalpriceAfterPartialUpdate = js.getInt("totalprice");
        Assert.assertEquals(totalpriceAfterPartialUpdate,200);

        // Get booking after update

        String responseGetBookingAfterUpdates =
                given().log().all()
                        .get("/booking/"+bookingID)
                        .then().log().all()
                        .assertThat().statusCode(200)
                        .extract().response().asString();

        js = new JsonPath(responseGetBookingAfterUpdates);
        int totalPriceAfterUpdates = js.getInt("totalprice");
        boolean depositPaidAfterUpdates = js.getBoolean("depositpaid");

        Assert.assertEquals(totalPriceAfterUpdates, 200);
        Assert.assertTrue(depositPaidAfterUpdates);

        // Delete booking

        given().log().all()
                .header("Content-Type", "application/json")
                .header("Cookie","token="+token)
                .when()
                .delete("/booking/"+bookingID)
                .then().log().all()
                .assertThat().statusCode(201);

        // Verifying that booking is deleted

        given().log().all()
                .when()
                .get("/booking/"+bookingID)
                .then().log().all()
                .assertThat().statusCode(404);

    }
}
