import React from 'react';

import styles from "./Main.module.css"
import {CoordinatesForm} from "../../forms/coordinates";
import Graph from "../../graph";
import ResultsTable from "../../table";
import store from "../../../redux/store.ts";
import {getResultsThunk} from "../../../redux/actions/resultsActions.ts";

interface MainPageState {
    notification: string | null;
}

export default class MainPage extends React.Component<object, MainPageState> {

    constructor(props: object) {
        super(props);
        this.state = {
            notification: null
        };
    }

    componentDidMount() {
        try {
            store.dispatch(getResultsThunk(1, 10, () => {}, () => {
                this.setState({ notification: "Сервер недоступен." });
            }));
        } catch (error) {
            this.setState({ notification: "Сервер недоступен." });
        }
    }

    handleQuitButton = () => {
        localStorage.removeItem("token");
        window.location.href = '/';
    }
    
    setNotification = (message: string | null) => {
        this.setState({ notification: message });
    }

    render() {
        return (
            <div className={styles.main}>
                {this.state.notification && (
                    <div className={styles.notification}>
                        {this.state.notification}
                    </div>
                )}
                <div className={styles.mainWrapper}>
                    <div className={styles.coordsAndQuitWrapper}>
                        <button 
                            className={styles.submitButtonRed} 
                            onClick={this.handleQuitButton}>
                            Выйти
                        </button>
                        <CoordinatesForm/>
                    </div>
                    <Graph setNotification={this.setNotification} />
                    <ResultsTable />
                </div>
            </div>
        )
    }
}