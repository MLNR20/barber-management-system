/*
 * Reusable form in a Flowbite modal. Load after flowbite.min.js.
 *
 *   const form = createFormModal({
 *       title: 'Add Barber',
 *       url: 'resources/barbers',          // the form is POSTed here as JSON
 *       fields: [{name: 'firstName', label: 'First name', required: true}],
 *       onSaved: function (saved) { }
 *   });
 *   form.open();
 *
 * A field takes name, label, and optionally type, maxlength, required and value
 * (a value, or a function returning one). Empty fields are left out of the request.
 */
function createFormModal(options) {
    function element(tag, className, text) {
        const node = document.createElement(tag);
        node.className = className || '';
        node.textContent = text || '';
        return node;
    }

    const overlay = element('div', 'fixed inset-0 z-50 hidden h-full w-full items-center justify-center overflow-y-auto p-4');
    overlay.tabIndex = -1;
    overlay.setAttribute('aria-hidden', 'true');

    const form = element('form', 'relative max-h-full w-full max-w-md overflow-y-auto rounded-lg bg-white p-5 shadow');
    const error = element('div', 'mb-4 hidden rounded-lg bg-red-50 p-4 text-sm text-red-800');
    error.setAttribute('role', 'alert');
    form.append(element('h2', 'mb-4 text-lg font-semibold text-gray-900', options.title), error);

    const inputs = options.fields.map(function (field) {
        const label = element('label', 'mb-4 block text-sm font-medium text-gray-900', field.label);
        const input = element('input', 'mt-2 block w-full rounded-lg border border-gray-300 bg-gray-50 p-2.5 text-sm text-gray-900 focus:border-primary-500 focus:ring-primary-500');
        input.type = field.type || 'text';
        input.name = field.name;
        input.required = Boolean(field.required);
        if (field.maxlength) {
            input.maxLength = field.maxlength;
        }
        label.appendChild(input);
        form.appendChild(label);
        return input;
    });

    const cancel = element('button', 'rounded-lg border border-gray-200 bg-white px-5 py-2.5 text-sm font-medium text-gray-900 hover:bg-gray-100', 'Cancel');
    cancel.type = 'button';
    const save = element('button', 'rounded-lg bg-primary-700 px-5 py-2.5 text-sm font-medium text-white hover:bg-primary-800 focus:outline-none focus:ring-4 focus:ring-primary-300 disabled:opacity-50', 'Save');
    save.type = 'submit';
    const actions = element('div', 'flex justify-end gap-2');
    actions.append(cancel, save);
    form.appendChild(actions);
    overlay.appendChild(form);
    document.body.appendChild(overlay);

    const modal = new Modal(overlay);
    cancel.addEventListener('click', function () { modal.hide(); });

    function showError(message) {
        error.textContent = message;
        error.classList.toggle('hidden', !message);
    }

    form.addEventListener('submit', async function (event) {
        event.preventDefault();
        const data = {};
        inputs.forEach(function (input) {
            if (input.value.trim()) {
                data[input.name] = input.value.trim();
            }
        });
        showError('');
        save.disabled = true;
        try {
            const response = await fetch(options.url, {
                method: 'POST',
                headers: {'Content-Type': 'application/json', 'Accept': 'application/json'},
                body: JSON.stringify(data)
            });
            if (!response.ok) {
                const body = await response.json().catch(function () { return {}; });
                throw new Error(body.error || 'Request failed (' + response.status + ').');
            }
            const saved = await response.json();
            modal.hide();
            options.onSaved(saved);
        } catch (e) {
            showError(e.message);
        } finally {
            save.disabled = false;
        }
    });

    return {
        open: function () {
            form.reset();
            options.fields.forEach(function (field, i) {
                const value = typeof field.value === 'function' ? field.value() : field.value;
                inputs[i].value = value || '';
            });
            showError('');
            modal.show();
            inputs[0].focus();
        }
    };
}
