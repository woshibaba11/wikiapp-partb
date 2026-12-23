/* ==========================================================================
   MP Wiki - client-side validation and small interface helpers.
   HTML validation (required, minlength, maxlength, pattern) stops invalid
   input before it leaves the browser; this file adds JavaScript checks for
   rules HTML cannot express (passwords must match, new category name, ...).
   ========================================================================== */

document.addEventListener('DOMContentLoaded', function () {
    setupPasswordToggles();
    setupForgotPasswordLink();
    setupConfirmForms();
    setupRegistrationValidation('registerForm', 'registerError');
    setupRegistrationValidation('adminRegisterForm', 'registerError');
    setupArticleForm();
    setupCategoryForm();
});

/* Show / hide the password when the eye button is clicked. */
function setupPasswordToggles() {
    var buttons = document.querySelectorAll('.toggle-password');
    buttons.forEach(function (button) {
        button.addEventListener('click', function () {
            var input = document.getElementById(button.getAttribute('data-target'));
            if (!input) {
                return;
            }
            var showing = input.type === 'text';
            input.type = showing ? 'password' : 'text';
            button.setAttribute('aria-label', showing ? 'Show password' : 'Hide password');
            input.focus();
        });
    });
}

/* "Forgot password?" is only a friendly hint in this assignment application. */
function setupForgotPasswordLink() {
    var link = document.getElementById('forgotLink');
    if (!link) {
        return;
    }
    link.addEventListener('click', function (event) {
        event.preventDefault();
        window.alert('Please contact the wiki administrator to reset your password.');
    });
}

/* Ask for confirmation before saving changes or deleting a category. */
function setupConfirmForms() {
    var forms = document.querySelectorAll('form[data-confirm]');
    forms.forEach(function (form) {
        form.addEventListener('submit', function (event) {
            if (!window.confirm(form.getAttribute('data-confirm'))) {
                event.preventDefault();
            }
        });
    });
}

/* Client-side checks for the registration forms (member and admin). */
function setupRegistrationValidation(formId, errorElementId) {
    var form = document.getElementById(formId);
    if (!form) {
        return;
    }
    var username = form.querySelector('input[name="username"]');
    var password = form.querySelector('input[name="password"]');
    var confirmPassword = form.querySelector('input[name="confirmPassword"]');
    var errorBox = document.getElementById(errorElementId);

    function showError(message, field) {
        if (errorBox) {
            errorBox.textContent = message;
            errorBox.classList.add('visible');
        }
        if (field) {
            field.focus();
        }
    }

    form.addEventListener('submit', function (event) {
        var name = username.value.trim();
        if (!/^[A-Za-z0-9_]{3,20}$/.test(name)) {
            event.preventDefault();
            showError('Username must be 3-20 characters using letters, numbers or underscores only.', username);
            return;
        }
        if (password.value.length < 6) {
            event.preventDefault();
            showError('Password must be at least 6 characters long.', password);
            return;
        }
        if (password.value !== confirmPassword.value) {
            event.preventDefault();
            showError('Passwords do not match. Please re-enter them.', confirmPassword);
            return;
        }
        if (errorBox) {
            errorBox.classList.remove('visible');
        }
    });
}

/* Article form: toggle the "new category" field and verify the content. */
function setupArticleForm() {
    var form = document.getElementById('articleForm');
    if (!form) {
        return;
    }
    var categorySelect = document.getElementById('categoryId');
    var newCategoryBox = document.getElementById('newCategoryBox');
    var newCategoryInput = document.getElementById('newCategoryName');
    var titleInput = document.getElementById('title');
    var contentInput = document.getElementById('content');
    var errorBox = document.getElementById('articleError');

    function syncNewCategoryField() {
        if (!categorySelect || !newCategoryBox || !newCategoryInput) {
            return;
        }
        var isNew = categorySelect.value === 'new';
        newCategoryBox.hidden = !isNew;
        newCategoryInput.disabled = !isNew;
        newCategoryInput.required = isNew;
    }

    if (categorySelect) {
        categorySelect.addEventListener('change', function () {
            syncNewCategoryField();
            if (categorySelect.value === 'new' && newCategoryInput) {
                newCategoryInput.focus();
            }
        });
        syncNewCategoryField();
    }

    form.addEventListener('submit', function (event) {
        var title = titleInput.value.trim();
        var content = contentInput.value.trim();
        var message = '';

        if (title.length < 3) {
            message = 'Title must be at least 3 characters long.';
            titleInput.focus();
        } else if (!categorySelect.value) {
            message = 'Please choose a category for this article.';
            categorySelect.focus();
        } else if (categorySelect.value === 'new' && newCategoryInput.value.trim().length < 2) {
            message = 'Please type a name for the new category (at least 2 characters).';
            newCategoryInput.focus();
        } else if (content.length < 10) {
            message = 'Article content must be at least 10 characters long.';
            contentInput.focus();
        }

        if (message) {
            event.preventDefault();
            if (errorBox) {
                errorBox.textContent = message;
                errorBox.classList.add('visible');
            }
        } else if (errorBox) {
            errorBox.classList.remove('visible');
        }
    });
}

/* Category form: trim the name and require at least two characters. */
function setupCategoryForm() {
    var form = document.getElementById('categoryForm');
    if (!form) {
        return;
    }
    var nameInput = document.getElementById('name');
    var errorBox = document.getElementById('categoryError');

    form.addEventListener('submit', function (event) {
        var name = nameInput.value.trim();
        if (name.length < 2) {
            event.preventDefault();
            if (errorBox) {
                errorBox.textContent = 'Category name must be at least 2 characters long.';
                errorBox.classList.add('visible');
            }
            nameInput.focus();
        } else if (errorBox) {
            errorBox.classList.remove('visible');
        }
    });
}