import type {
    ResultItem,
    CoordinatesRequest, AppAction, PageResponse
} from '../types.ts';
import {formatHitResponse} from '../types.ts';
import { SERVER_URL } from '../../config.ts';
import type { Dispatch } from 'redux';
import store from "../store.ts";


export interface GetResultsSuccessAction {
    type: 'GET_RESULTS_ACTION';
    payload: {
        results: ResultItem[],
        totalPages: number
    };
}

export interface GetResultsFailAction {
    type: 'GET_RESULTS_FAIL_ACTION';
    payload: string;
}

export interface ResultRequestStartAction {
    type: 'RESULT_REQUEST_START_ACTION';
    payload: null;
}

export interface ResultRequestFailAction {
    type: 'RESULT_REQUEST_FAIL_ACTION';
    payload: string;
}

export interface DeleteResultSuccessAction {
    type: 'DELETE_RESULT_SUCCESS';
    payload: number;
}

export interface AddResultSuccessAction {
    type: 'ADD_RESULT_SUCCESS_ACTION';
    payload: ResultItem;
}

export interface ChangeRAction {
    type: 'CHANGE_R';
    payload: number;
}


export interface ResetErrorAction {
    type: 'RESET_ERROR_ACTION';
    payload: null;
}

export interface SetPage {
    type: 'SET_PAGE';
    payload: number;
}

export interface SetTotalPages {
    type: 'SET_TOTAL_PAGES';
    payload: number;
}


export type ResultsActionType = GetResultsSuccessAction
    | GetResultsFailAction
    | ResultRequestStartAction
    | ResultRequestFailAction
    | AddResultSuccessAction
    | ChangeRAction
    | DeleteResultSuccessAction
    | ResetErrorAction | SetPage | SetTotalPages;

export const createGetResultsSuccess = (results: {results: ResultItem[], totalPages: number}): GetResultsSuccessAction => ({
    type: 'GET_RESULTS_ACTION',
    payload: results
});

export const createGetResultsFail = (error: string): GetResultsFailAction => ({
    type: 'GET_RESULTS_FAIL_ACTION',
    payload: error
});

export const createAddResultSuccess = (result: ResultItem): AddResultSuccessAction => ({
    type: 'ADD_RESULT_SUCCESS_ACTION',
    payload: result
});

export const createStartLoading = (): ResultRequestStartAction => ({
    type: 'RESULT_REQUEST_START_ACTION',
    payload: null
});

export const createDeleteResultSuccess = (id: number): DeleteResultSuccessAction => ({
    type: 'DELETE_RESULT_SUCCESS',
    payload: id
});

export const createResultRequestFail = (message: string): ResultRequestFailAction => ({
    type: 'RESULT_REQUEST_FAIL_ACTION',
    payload: message
});

export const setPage = (page: number): SetPage => ({
    type: 'SET_PAGE',
    payload: page
});

export const setTotalPages = (pages: number): SetTotalPages => ({
    type: 'SET_TOTAL_PAGES',
    payload: pages
});

export const createErrorResetAction = (): ResetErrorAction => ({
    type: 'RESET_ERROR_ACTION',
    payload: null
})

export const changeR = (r: number): ChangeRAction => ({
    type: 'CHANGE_R',
    payload: r
})


export const getResultsThunk = (page: number, pageSize: number, onSuccess: () => void = () => {}, onError: (error: string) => void = () => {}) => {
    return async (dispatch: Dispatch<AppAction>) => {
        dispatch(createStartLoading())
        const backendPage = page - 1;
        try {
            const response = await fetch(`${SERVER_URL}/api/hit?page=${backendPage}&size=${pageSize}`, {
                method: 'GET',
                headers: {
                    Authorization: `Bearer ${localStorage.getItem("token")}`
                }
            });
            
            if (!response.ok) {
                throw new Error(`Get error with code: ${response.status}`);
            }
            
            const pageResponse: PageResponse = await response.json();
            const formattedResults = pageResponse.content.map(formatHitResponse);

            dispatch(createGetResultsSuccess({results: formattedResults, totalPages: pageResponse.totalPages}));
            onSuccess();
        } catch (error: any) {
            dispatch(createGetResultsFail(error.message));
            onError(error.message || "Сервер недоступен.");
            throw error;
        }
    };
};

export const deleteResultThunk = () => {
    return (dispatch: Dispatch<AppAction>) => {
        dispatch(createStartLoading())
        fetch(`${SERVER_URL}/api/hit` , {
            method: 'DELETE',
            headers: {
                Authorization: `Bearer ${localStorage.getItem("token")}`
            }
        })
            .then(response => {
                if (!response.ok) {
                    throw new Error(`Get error with code: ${response.status}`);
                }
                return response;
            })
            .then(() => {
                dispatch(createDeleteResultSuccess(0));
                store.dispatch(setPage(1));
            })
            .catch(error => {
                dispatch(createResultRequestFail(error.message));
            });
    };
};


export const addResultThunk = (formData: CoordinatesRequest) => {
    return async (dispatch: Dispatch<ResultsActionType>) => {
        dispatch(createStartLoading())
        try {
            const response = await fetch(`${SERVER_URL}/api/hit`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${localStorage.getItem("token")}`
                },
                body: JSON.stringify(formData)
            });
            
            if (!response.ok) {
                throw new Error(`Get error with code: ${response.status}`);
            }
            
            const pageResponse: PageResponse = await response.json();
            const formattedResults = pageResponse.content.map(formatHitResponse);
            
            dispatch(createGetResultsSuccess({
                results: formattedResults,
                totalPages: pageResponse.totalPages
            }));
            
            if(formattedResults && formattedResults.length > 0) {
                dispatch(createAddResultSuccess(formattedResults[0]));
            }
        } catch (error: any) {
            dispatch(createResultRequestFail(error.message));
            throw error;
        }
    }
};

