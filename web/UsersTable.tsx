import React, { useEffect, useState } from "react";

import { db } from "./firebaseConfig"; // Upravte cestu k vašej inicializácii Firebase

import { collection, onSnapshot } from "firebase/firestore";


interface User {

  id: string;

  name: string;

  lat: number | string;

  lng: number | string;

  state: string;

  status: string;

}


export const UsersTable: React.FC = () => {

  const [users, setUsers] = useState<User[]>([]);

  const [loading, setLoading] = useState(true);


  useEffect(() => {

    const usersCollection = collection(db, "users");


    // Načítanie v reálnom čase s odfiltrovaním neplatných dát

    const unsubscribe = onSnapshot(usersCollection, (snapshot) => {

      const usersList: User[] = [];


      snapshot.forEach((doc) => {

        const data = doc.data();

        

        // Ak bol dokument vymazaný, ale ostal ako "ghost" kvôli podkolekcii,

        // overíme, či má dokument vôbec nejaké vlastné polia

        if (doc.exists() && Object.keys(data).length > 0) {

          usersList.push({

            id: doc.id,

            name: data.name || "Používateľ bez mena",

            lat: data.latitude ?? "N/A",

            lng: data.longitude ?? "N/A",

            state: data.state || "N/A",

            status: data.status || "Aktívny",

          });

        }

      });


      setUsers(usersList);

      setLoading(false);

    });


    return () => unsubscribe();

  }, []);


  if (loading) return <div>Načítavam používateľov...</div>;


  return (

    <table>

      <thead>

        <tr>

          <th>ID Dokumentu</th>

          <th>Meno</th>

          <th>Súradnice</th>

          <th>Štát</th>

          <th>Status</th>

        </tr>

      </thead>

      <tbody>

        {users.map((user) => (

          <tr key={user.id}>

            <td>{user.id}</td>

            <td>{user.name}</td>

            <td>{user.lat}, {user.lng}</td>

            <td>{user.state}</td>

            <td>{user.status}</td>

          </tr>

        ))}

      </tbody>

    </table>

  );

};
