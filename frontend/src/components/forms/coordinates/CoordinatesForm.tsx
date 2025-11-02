import React, {type ChangeEvent} from 'react';
import type {CoordinatesRequest} from '../../../redux/types.ts';
import styles from '../Form.module.css';
import store from "../../../redux/store.ts";
import {addResultThunk, changeR} from "../../../redux/actions/resultsActions.ts";
import {Decimal} from 'decimal.js';


interface CoordinatesFormState {
    selectedX: string[]
    y: string
    r: string
    errors: {
        y: string | null,
        r: string | null,
        x: string | null;
    }
    notification: string | null
}

export class CoordinatesForm extends React.Component<object, CoordinatesFormState> {
    xArray = ['-5', '-4', '-3', '-2', '-1', '0', '1', '2', '3'];
    rArray = ['1', '2', '3', '4'];

    constructor(props: object) {
        super(props);
        this.state = {
            selectedX: [],
            y: '',
            r: '',
            errors: {
                y: null,
                r: null,
                x: null
            },
            notification: null
        };
    }

    handleChange = (e: ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
        const {name, value} = e.target;
        if (name === 'x') {
            const checkbox = e.target as HTMLInputElement;
            const checked = checkbox.checked;

            this.setState(prevState => {
                const selectedX = checked
                    ? [...prevState.selectedX, value]
                    : prevState.selectedX.filter(x => x !== value);
                return {...prevState, selectedX};
            });
        } else if (name === 'y') {
            let cleanValue = value.replace(/[^0-9.,-]/g, ''); // Только цифры, точка, запятая, минус
            cleanValue = cleanValue.replace(/,/g, '.'); // Заменяем запятую на точку

            if ((cleanValue.match(/\./g) || []).length > 1) {
                cleanValue = cleanValue.substring(0, cleanValue.lastIndexOf('.'));
            }

            if (cleanValue.indexOf('-') > 0) {
                cleanValue = cleanValue.replace(/-/g, '');
            }

            if (cleanValue.length > 1 && cleanValue.includes('-')) {
                cleanValue = cleanValue.replace(/-/g, '');
                cleanValue = '-' + cleanValue;
            }

            this.setState({
                ...this.state,
                [name]: cleanValue
            });
        } else {
            this.setState({
                ...this.state,
                [name]: value
            })
            if (name == 'r') {
                store.dispatch(changeR(Number(value)));
            }
        }
    };

    validateY = (y: string): string | null => {
        if (!y.trim()) {
            return "Выберите значение Y";
        }
        const yStr = y.trim().replace(',', '.');

        try {
            const yDecimal = new Decimal(yStr);

            // Проверка границ: Y должно быть от -3 до 3 включительно
            if (yDecimal.lt(-3) || yDecimal.gt(3)) {
                return "Y должно быть от -3 до 3";
            }

            return null;
        } catch (error) {
            return "Y должно быть числом";
        }
    }

    validateR = (r: string): string | null => {
        if (!r || r.trim() === '') {
            return "Выберите радиус R";
        }
        const rNum = Number(r);
        if (rNum <= 0) {
            return "R должен быть положительным";
        }
        return null;
    }

    validateX = (selectedX: string[]): string | null => {
        if (selectedX.length === 0) {
            return "Выберите хотя бы одно значение X";
        }
        return null;
    }


    handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        const yError = this.validateY(this.state.y);
        const rError = this.validateR(this.state.r);
        const xError = this.validateX(this.state.selectedX);

        this.setState({
            ...this.state,
            errors: {
                r: rError,
                y: yError,
                x: xError
            },
            notification: null
        });
        if (yError || rError || xError) return;

        const formData: CoordinatesRequest = {
            xlist: this.state.selectedX.map(x => Number(x.trim().replace(",", "."))),
            y: new Decimal(this.state.y.trim().replace(",", ".")).toNumber(),
            r: Number(this.state.r.trim().replace(",", "."))
        };

        try {
            await store.dispatch(addResultThunk(formData));
            if (this.state.notification) {
                this.setState({
                    ...this.state,
                    notification: null
                });
            }
        } catch (error: any) {
            let errorMessage = "Сервер недоступен. Попробуйте позже.";
            if (error.message && error.message.includes('Failed to fetch') || error.name === 'TypeError') {
                errorMessage = "Сервер недоступен.";
            }
            this.setState({
                ...this.state,
                notification: errorMessage
            });
        }
    };

    render() {
        return (
            <div className={styles.formContainer}>
                <form onSubmit={this.handleSubmit} className={styles.form}>
                    <div className={styles.formGroup}>
                        <label className={styles.label}>X</label>
                        <div className={styles.checkboxGroup}>
                            {this.xArray.map(value => (
                                <label key={value} className={styles.checkboxLabel}>
                                    <input
                                        type="checkbox"
                                        name="x"
                                        value={value}
                                        checked={this.state.selectedX.includes(value)}
                                        onChange={this.handleChange}
                                        className={styles.checkboxInput}
                                    />
                                    <span className={styles.checkboxText}>{value}</span>
                                </label>
                            ))}
                        </div>
                        {this.state.errors.x &&
                            (<label className={styles.errorMessage}>{this.state.errors.x}</label>)
                        }
                    </div>

                    <div className={styles.formGroup}>
                        <label htmlFor="y-input" className={styles.label}>
                            Y
                        </label>
                        <input id="y-input" type="text"
                               value={this.state.y} name="y"
                               placeholder="От -3 до 3"
                               className={styles.textInput} onChange={this.handleChange}
                        />
                        {this.state.errors.y &&
                            (<label className={styles.errorMessage}>{this.state.errors.y}</label>)
                        }
                    </div>

                    <div className={styles.formGroup}>
                        <label className={styles.label}>R</label>
                        <div className={styles.checkboxGroup}>
                            {this.rArray.map(value => (
                                <label key={value} className={styles.checkboxLabel}>
                                    <input
                                        type="checkbox"
                                        name="r"
                                        value={value}
                                        checked={this.state.r === value}
                                        onChange={(e) => {
                                            if (e.target.checked) {
                                                this.setState({r: value});
                                                store.dispatch(changeR(Number(value)));
                                            }
                                        }}
                                        className={styles.checkboxInput}
                                    />
                                    <span className={styles.checkboxText}>{value}</span>
                                </label>
                            ))}
                        </div>
                        {this.state.errors.r &&
                            (<label className={styles.errorMessage}>{this.state.errors.r}</label>)
                        }
                    </div>

                    <button type="submit" className={styles.submitButton}>
                        Отправить
                    </button>
                    {this.state.notification &&
                        <div className={styles.notification}>
                            {this.state.notification}
                        </div>
                    }
                </form>
            </div>
        );
    }
}
