import styles from './Header.module.css';
import React from 'react';


export class Header extends React.Component {
    render() {
        return (
            <header className={styles.header}>
                <p>Девятых Павел P3210</p>
                <p>Вариант 11</p>
            </header>
        );
    }
}

