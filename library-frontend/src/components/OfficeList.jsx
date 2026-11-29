import React, { useState, useEffect } from "react";
import axios from "axios";

const OfficeList = () => {
  const [offices, setOffices] = useState([]);
  const [search, setSearch] = useState("");

  async function loadOffices() {
    try {
      const response = await axios.get("http://localhost:8080/api/office/all");
      setOffices(response.data);
    } catch (error) {
      alert("Could not load offices");
    }
  }

  useEffect(() => {
    loadOffices();
  }, []);

  async function deleteOffice(officeNumber) {
    if (!window.confirm("Delete office " + officeNumber + "?")) {
      return;
    }
    try {
      await axios.delete(
        `http://localhost:8080/api/office/delete/number/${officeNumber}`
      );
      alert("Office successfully deleted");
      loadOffices(); // refresh the table
    } catch (error) {
      alert(error.response ? error.response.data : "Office not deleted");
    }
  }

  // filter by office name OR office number
  const filteredOffices = offices.filter((office) => {
    const text = search.toLowerCase();
    return (
      String(office.name).toLowerCase().includes(text) ||
      String(office.officeNumber).toLowerCase().includes(text)
    );
  });

  return (
    <div>
      <h1>AVAILABLE OFFICES</h1>

      <input
        type="text"
        placeholder="Search by office name or number"
        value={search}
        onChange={(e) => setSearch(e.target.value)}
      />

      <br />
      <br />

      <table border="1" cellPadding="8">
        <thead>
          <tr>
            <th>Office Number</th>
            <th>Office Name</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
          {filteredOffices.length === 0 ? (
            <tr>
              <td colSpan="3">No offices found</td>
            </tr>
          ) : (
            filteredOffices.map((office) => (
              <tr key={office.id || office.officeNumber}>
                <td>{office.officeNumber}</td>
                <td>{office.name}</td>
                <td>
                  <button onClick={() => deleteOffice(office.officeNumber)}>
                    DELETE
                  </button>
                </td>
              </tr>
            ))
          )}
        </tbody>
      </table>
    </div>
  );
};

export default OfficeList;
