package com.saucedemo.tests;

import java.io.FileReader;
import java.lang.reflect.Type;
import java.util.List;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.saucedemo.base.BaseTest;

public class AccRegistrationTest extends BaseTest {

    // JSON fields-ஐ அப்படியே மேப் பண்ண Java Record
    public record User(String firstName, String lastName, String email, String password) {}

    // 1. JSON ஃபைலைப் படிச்சு TestNG-க்கு ஒவ்வொரு யூசரா கொடுக்கும்
    @DataProvider(name = "userData")
    public Object[][] getUserData() throws Exception {
        FileReader reader = new FileReader("src/test/resources/test-data/users.json");
        Type listType = new TypeToken<List<User>>() {}.getType();
        List<User> users = new Gson().fromJson(reader, listType);
        reader.close();

        Object[][] data = new Object[users.size()][1];
        for (int i = 0; i < users.size(); i++) {
            data[i][0] = users.get(i);
        }
        return data;
    }

    // 2. ஒவ்வொரு யூசருக்கும் இந்த டெஸ்ட் தனித்தனியா ரன் ஆகும்
    @Test(dataProvider = "userData")
    public void accRegistration(User user) {
        System.out.println("Running registration for: " + user.email());

        page.navigate("/");
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Sign up")).click();

        page.locator("input#first_name").fill(user.firstName());
        page.locator("input#last_name").fill(user.lastName());
        page.locator("input#email").fill(user.email());
        page.locator("input#password").fill(user.password());
        page.locator("input[value='Create']").click();
    }
}