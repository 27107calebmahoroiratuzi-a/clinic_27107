import React, { useState } from "react";
import Button from "./Button";
import axios from "axios";

const Office = () => {
  const [officeNumber, setOfficeNumber] = useState("");
  const [officeName, setOfficeName] = useState("");
  const [officeDelete, setOfficeDelete] = useState("");

  async function saveOffice() {
    try {
      const response = await axios.post("http://localhost:8080/api/office/save", {
        officeNumber: officeNumber,
        name: officeName,
      });

      if (response.status == 201) {
        alert("Office saved successfully");
      } else {
        alert("Office not saved");
      }
    } catch (error) {
      alert("Office not saved");
    }
  }

  async function deleteOffice() {
    try {
      const response = await axios.delete(
        `http://localhost:8080/api/office/delete/number/${officeDelete}`
      );

      if (response.status == 200) {
        alert("Office successfully deleted");
      }
    } catch (error) {
      // 404 from the backend lands here
      alert(error.response ? error.response.data : "Office not deleted");
    }
  }

  return (
    <div>
      <h1>OFFICE</h1>
      <div>
        <label>Officer Number</label>
        <input type="text" onChange={(e) => setOfficeNumber(e.target.value)} />
        <br />
        <label>Officer Name</label>
        <input type="text" onChange={(e) => setOfficeName(e.target.value)} />
        <br />
        <Button buttonLabel="SAVE" action={saveOffice} />
        <br />
        <br />
        <label>Officer Number to delete</label>{" "}
        <input type="text" onChange={(e) => setOfficeDelete(e.target.value)} />
        <Button buttonLabel="DELETE" action={deleteOffice} />
      </div>
    </div>
  );
};

export default Office;