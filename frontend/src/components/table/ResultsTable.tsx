import React from 'react';
import styles from './ResultsTable.module.css';
import {connect} from "react-redux";
import type {ResultItem, RootState} from "../../redux/types.ts";
import {deleteResultThunk, getResultsThunk, setPage} from "../../redux/actions/resultsActions.ts";
import store from "../../redux/store.ts";

interface TimeParts {
    year?: string;
    month?: string;
    day?: string;
    hour?: string;
    minute?: string;
    second?: string;
}

class ResultsTable extends React.Component<any> {
    state = {
        gotoPage: '',
        error: null as string | null
    };

    handleClearResults = () => {
        // Бэкенд удаляет все результаты пользователя
        store.dispatch(deleteResultThunk())
    }

    handleSetPageButton = (page: number) => {
        store.dispatch(setPage(page))
    }

    handlePageButtonClick = (page: number, pageSize: number) => {
        store.dispatch(getResultsThunk(page, pageSize));
    }

    handleGotoPageChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        this.setState({ gotoPage: e.target.value, error: null });
    }

    handleGotoPage = () => {
        const { totalPages } = this.props;
        const maxPage = Math.max(1, totalPages);
        const pageStr = this.state.gotoPage.trim();
        
        if (!pageStr) {
            this.setState({ error: `Введите число от 1 до ${maxPage}` });
            return;
        }
        
        const page = parseInt(pageStr);
        if (isNaN(page)) {
            this.setState({ error: `Введите число от 1 до ${maxPage}` });
            return;
        }
        
        if (page !== parseFloat(pageStr)) {
            this.setState({ error: `Введите целое число от 1 до ${maxPage}` });
            return;
        }

        if (page < 1 || page > maxPage) {
            this.setState({ error: `Введите число от 1 до ${maxPage}` });
            return;
        }
        
        this.handleSetPageButton(page);
        this.handlePageButtonClick(page, 10);
        this.setState({ gotoPage: '', error: null });
    }


    parseTimestamp = (timestamp: string): TimeParts => {
        const parts = timestamp.match(/(\d{2})\.(\d{2})\.(\d{4}), (\d{2}):(\d{2}):(\d{2})/);
        
        if (!parts) {
            console.error("Некорректный формат метки времени:", timestamp);
            return {};
        }

        return {
            day: parts[1],
            month: parts[2],
            year: parts[3],
            hour: parts[4],
            minute: parts[5],
            second: parts[6]
        };
    };
        
    render() {
        const { results = [], loading, page, totalPages = 1 } = this.props;
        const currentPage = page;
        const resultsInPage = 10;



        return (
            <div className={styles.resultsContainer}>
                <div style={{display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '15px'}}>
                    <h2>История результатов</h2>
                    <button 
                        onClick={() => this.handleClearResults()}
                        className={styles.clearButton}>
                        Очистить результаты
                    </button>
                </div>
                <div className={styles.tableWrapper}>
                    <table className={styles.resultsTable}>
                        <thead>
                        <tr>
                            <th>X</th>
                            <th>Y</th>
                            <th>R</th>
                            <th>Результат</th>
                            <th colSpan={6}>Время начала проверки</th>
                            <th>Время выполнения (мс)</th>
                        </tr>
                        <tr>
                        <th colSpan={4}></th>
                        <th>Год</th>
                        <th>Мес.</th>
                        <th>День</th>
                        <th>Ч</th>
                        <th>М</th>
                        <th>С</th>
                        <th></th>
                        </tr>
                        </thead>
                        <tbody>
                        {results.map((result: ResultItem) => {
                            const timeParts = this.parseTimestamp(result.formattedTimestamp);
                            return (
                                <tr key={result.id}>
                                    <td>{result.x}</td>
                                    <td>{result.y}</td>
                                    <td>{result.r}</td>
                                    <td className={result.hit ? styles.hit : styles.miss}>
                                        {result.hit ? "Попадание" : "Промах"}
                                    </td>
                                    <td>{timeParts.year || '-'}</td>
                                    <td>{timeParts.month || '-'}</td>
                                    <td>{timeParts.day || '-'}</td>
                                    <td>{timeParts.hour || '-'}</td>
                                    <td>{timeParts.minute || '-'}</td>
                                    <td>{timeParts.second || '-'}</td>
                                    <td>{result.formattedExecutionTime}</td>
                                </tr>
                            )
                        })}
                        </tbody>
                    </table>
                    {loading && <div className={styles.loadingOverlay}></div>}
                </div>
                <div className={styles.pagination}>
                    <button
                        className={currentPage === 1 ? styles.disabled : ''}
                        onClick={() => {
                            if (currentPage > 1) {
                                const page = currentPage - 1;
                                this.handleSetPageButton(page);
                                this.handlePageButtonClick(page, resultsInPage);
                            }
                        }}
                        disabled={currentPage === 1}>
                        Предыдущая
                    </button>
                    <span className={styles.pageInfo}>
                        Страница {currentPage} из {Math.max(1, totalPages)}
                    </span>
                    <button
                        className={currentPage >= Math.max(1, totalPages) ? styles.disabled : ''}
                        onClick={() => {
                            const maxPage = Math.max(1, totalPages);
                            if (currentPage < maxPage) {
                                const page = currentPage + 1;
                                this.handleSetPageButton(page);
                                this.handlePageButtonClick(page, resultsInPage);
                            }
                        }}
                        disabled={currentPage >= Math.max(1, totalPages)}>
                        Следующая
                    </button>
                </div>
                <div className={styles.gotoPageContainer}>
                    <input
                        type="number"
                        min="1"
                        max={Math.max(1, totalPages)}
                        placeholder={`1-${Math.max(1, totalPages)}`}
                        value={this.state.gotoPage}
                        onChange={this.handleGotoPageChange}
                        className={styles.pageInput}
                        onKeyPress={(e) => {
                            if (e.key === 'Enter') {
                                this.handleGotoPage();
                            }
                        }}
                    />
                    <button 
                        onClick={this.handleGotoPage}
                        className={styles.gotoButton}>
                        Перейти
                    </button>
                    {this.state.error && (
                        <span className={styles.errorMessage}>{this.state.error}</span>
                    )}
                </div>
            </div>
    
        );
    }
}

const mapStateToProps = (state: RootState) => ({
    results: state.results.results,
    loading: state.results.loading,
    error: state.results.error,
    r: state.results.r,
    page: state.results.page,
    totalPages: state.results.totalPages,
});

export default connect(mapStateToProps)(ResultsTable);