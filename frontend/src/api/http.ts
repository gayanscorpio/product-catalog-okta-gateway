import axios from "axios";

export const http = axios.create({ baseURL: "/api", withCredentials: true }); // every call goes to /api/..., same origin; send cookies
// axios automatically copies the XSRF-TOKEN cookie into the X-XSRF-TOKEN header on POST/PUT/DELETE

http.interceptors.response.use(                  // runs on every response
    (response) => response,                        // success: pass it through
    (error) => {
        if (error.response?.status === 401) {        // not logged in, or session expired
            window.location.href = "/oauth2/authorization/idp"; // start the login flow (diagram 1)
        }
        return Promise.reject(error);                // other errors go to the caller as usual
    }
);