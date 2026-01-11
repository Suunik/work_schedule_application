import {jwtDecode} from "jwt-decode";

export function getToken() {
  return localStorage.getItem("user-token");
}

export function getDecodedToken() {
  return jwtDecode(getToken())
}

export function getRole() {
  const token = getToken();
  if (!token) return null;
    
  return jwtDecode(token)["role"];
}

export function getOrganizationId() {
  const token = getToken();
  if (!token) return null;

  return jwtDecode(token)["organizationId"];
}

export function isLoggedIn() {
  return !!getToken();
}

export function logOut() {
  localStorage.removeItem("user-token");
  sessionStorage.clear()
  globalThis.location.href = "/login";
}

export function requireAuth(to, from, next) {
  if (isLoggedIn()) {
    next();
  } else {
    next("/login");
  }
}

export function requireOrganization(to, from, next) {
  if (!isLoggedIn()) {
    next("/login");
    return;
  }

  const role = getRole();

  if (role === "organization") {
    next();
  } else {
    next("/");
  }
}

export default {
  getToken,
  isLoggedIn,
  logOut,
  requireAuth,
  requireOrganization,
  getDecodedToken,
  getOrganizationId
};
