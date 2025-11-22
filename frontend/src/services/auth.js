export function getToken() {
  return localStorage.getItem("user-token");
}

export function isLoggedIn() {
  return !!getToken();
}

export function logOut() {
  localStorage.removeItem("user-token");
  sessionStorage.clear();
}

export function requireAuth(to, from, next) {
  if (!isLoggedIn()) {
    next("/login");
  } else {
    next();
  }
}

export default {
  getToken,
  isLoggedIn,
  logOut,
  requireAuth
};
