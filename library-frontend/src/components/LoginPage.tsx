import { useState } from "react";
import Button from "./Button";

function LoginPage() {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");

  function loginAction() {
    alert(`The username is ${username} and the password is ${password}`);
  }

  return (
    <div>
      <h2>Login</h2>
      <div>
        <label htmlFor="username">Username</label>
        <input
          id="username"
          type="text"
          value={username}
          onChange={(e) => setUsername(e.target.value)}
        />
      </div>
      <div>
        <label htmlFor="password">Password</label>
        <input
          id="password"
          type="password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
        />
      </div>
      <Button buttonLabel="Login" action={loginAction} />
    </div>
  );
}

export default LoginPage;