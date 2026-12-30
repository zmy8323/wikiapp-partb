/*
  Student Name : Zhuang Mingyu
  Student ID   : S1580570
  Unit         : BIT235 - Object Oriented Programming (Java OOP)
  Assessment   : Assessment 2 - Part B (Wiki Application Project)
  File         : app.js - client side validation, keeps invalid input from reaching the server
*/
(function () {
    "use strict";

    function showError(form, message) {
        var box = form.querySelector("#formError");
        if (box) {
            box.textContent = message;
            box.hidden = false;
        }
    }

    function hideError(form) {
        var box = form.querySelector("#formError");
        if (box) {
            box.hidden = true;
        }
    }

    // Article form: title, category and body are checked before the request is sent
    var articleForm = document.querySelector("#articleForm");
    if (articleForm) {
        articleForm.addEventListener("submit", function (event) {
            var title = articleForm.querySelector("#title").value.trim();
            var category = articleForm.querySelector("#categoryId").value;
            var body = articleForm.querySelector("#body").value.trim();

            if (title.length < 3) {
                event.preventDefault();
                showError(articleForm, "The title needs at least 3 characters.");
                return;
            }
            if (title.length > 120) {
                event.preventDefault();
                showError(articleForm, "The title can be at most 120 characters.");
                return;
            }
            if (!category) {
                event.preventDefault();
                showError(articleForm, "Choose a category for the article.");
                return;
            }
            if (body.length < 20) {
                event.preventDefault();
                showError(articleForm, "The article text needs at least 20 characters.");
                return;
            }
            hideError(articleForm);
        });
    }

    // Category form: name length is checked here as well as with the HTML attributes
    var categoryForm = document.querySelector("#categoryForm");
    if (categoryForm) {
        categoryForm.addEventListener("submit", function (event) {
            var name = categoryForm.querySelector("#name").value.trim();
            if (name.length < 2) {
                event.preventDefault();
                showError(categoryForm, "The category name needs at least 2 characters.");
                return;
            }
            hideError(categoryForm);
        });
    }

    // Register form: name length, password length and the two passwords must agree
    var registerForm = document.querySelector("#registerForm");
    if (registerForm) {
        registerForm.addEventListener("submit", function (event) {
            var name = registerForm.querySelector("#username").value.trim();
            var password = registerForm.querySelector("#password").value;
            var confirm = registerForm.querySelector("#confirmPassword").value;

            if (name.length < 3 || name.length > 30) {
                event.preventDefault();
                showError(registerForm, "The username needs 3 to 30 characters.");
                return;
            }
            if (password.length < 6) {
                event.preventDefault();
                showError(registerForm, "The password needs at least 6 characters.");
                return;
            }
            if (password !== confirm) {
                event.preventDefault();
                showError(registerForm, "The two passwords do not match.");
                return;
            }
            hideError(registerForm);
            registerForm.querySelector("#username").value = name;
        });
    }

    // Login form: trim the username and stop a double submit
    var loginForm = document.querySelector("#loginForm");
    if (loginForm) {
        loginForm.addEventListener("submit", function () {
            var user = loginForm.querySelector("#username");
            user.value = user.value.trim();
            var button = loginForm.querySelector(".btn.primary");
            if (button) {
                button.disabled = true;
                button.textContent = "Checking...";
            }
        });
    }
}());
