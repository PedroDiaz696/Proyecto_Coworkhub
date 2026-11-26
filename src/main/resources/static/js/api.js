//funcion unica para llamar a la API. agrega el token y maneja los errores
const api = {
    token: sessionStorage.getItem('token'),

    setToken(token) {
        this.token = token;
        if (token) {
            sessionStorage.setItem('token', token); //se borra al cerrar la pestaña
        } else {
            sessionStorage.removeItem('token');
        }
    },

    async request(method, path, body) {
        const headers = {};
        if (this.token) headers['Authorization'] = 'Bearer ' + this.token;
        if (body) headers['Content-Type'] = 'application/json';

        //fetch hace la peticion HTTP, await espera la respuesta
        const response = await fetch(path, {method, headers, body: body ? JSON.stringify(body) : undefined});
        const text = await response.text();
        const data = text ? JSON.parse(text) : null;

        if (!response.ok) {
            const error = new Error(data?.error || 'Error ' + response.status);
            error.status = response.status;
            throw error;
        }
        return data;
    },

    get(path) { return this.request('GET', path); },
    post(path, body) { return this.request('POST', path, body); },
    patch(path) { return this.request('PATCH', path); }
};
