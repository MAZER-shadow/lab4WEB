import styles from './Header.module.css';
import React from 'react';


export class Header extends React.Component {
    render() {
        return (
            <header className={styles.header}>
                <p>Кудрявцева Руслана P3217</p>
                <p>Вариант 7543</p>
            </header>
        );
    }
}

