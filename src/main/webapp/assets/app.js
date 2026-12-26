var forms = document.querySelectorAll("form");

for (var i = 0; i < forms.length; i++) {

    forms[i].addEventListener("submit", function(event) {

        var action = this.querySelector('[name="action"]');

        if (!action) {
            return;
        }

        if (action.value === "cancel") {
            if (!window.confirm("Cancel this reservation?")) {
                event.preventDefault();
            }
        }

        if (action.value === "delete") {
            if (!window.confirm("Remove this flight?")) {
                event.preventDefault();
            }
        }

        if (action.value === "book") {
            if (!window.confirm("Confirm your reservation?")) {
                event.preventDefault();
            }
        }

        if (action.value === "signup") {
            if (this.elements.password.value !==
                this.elements.confirm.value) {

                alert("Passwords do not match!");
                event.preventDefault();
            }
        }
    });
}