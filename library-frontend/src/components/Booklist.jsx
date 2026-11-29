import React, { useState, useEffect } from "react";

const bookData = [
  { code: "Web001", name: "Full stack web technology", author: "Shema", price: 10000 },
  { code: "SOD001", name: "Mastering Software engineering", author: "Ines", price: 15000 },
  { code: "DSA001", name: "Data Structure and Algorithms", author: "John Doe", price: 20000 },
];

const cellStyle = { border: "1px solid black", padding: "8px", textAlign: "left" };

function Booklist() {
  const [books, setBooks] = useState([]);

  useEffect(() => {
    setBooks(bookData);
  }, []);

  return (
    <div>
      <p>These are the available books:</p>

      <table style={{ border: "10px purple",  width: "100%" }}>
        <thead>
          <tr>
            <th style={cellStyle}>Code</th>
            <th style={cellStyle}>Name</th>
            <th style={cellStyle}>Author</th>
            <th style={cellStyle}>Price</th>
          </tr>
        </thead>
        <tbody>
          {books.map((book) => (
            <tr key={book.code}>
              <td style={cellStyle}>{book.code}</td>
              <td style={cellStyle}>{book.name}</td>
              <td style={cellStyle}>{book.author}</td>
              <td style={cellStyle}>{book.price}</td>
            </tr>
          ))}
        </tbody>
      </table>

      <div style={{ paddingTop: "8px" }}>
        The total price for this is{" "}
        {books.reduce((total, book) => total + book.price, 0)}
      </div>
    </div>
  );
}

export default Booklist;