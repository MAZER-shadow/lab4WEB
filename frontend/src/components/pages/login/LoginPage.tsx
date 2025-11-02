import React from 'react';
import {Header} from "../../header";
import styles from "./Login.module.css"
import LoginForm from "../../forms/login";

export default class LoginPage extends React.Component {
    render() {
        return (
            <div className={styles.container}>
                 <div className={styles.content}>
                    <Header/>
                    <LoginForm/>
                 </div>
            </div>
        );
    }
}