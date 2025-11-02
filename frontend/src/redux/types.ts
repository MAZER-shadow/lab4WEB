import type {ResultsActionType} from "./actions/resultsActions.ts";
import type {AuthActionType} from "./actions/authActions.ts";

export interface ResultItem {
    id: number;
    x: string;
    y: string;
    r: number;
    hit: boolean;
    formattedTimestamp: string;
    formattedExecutionTime: string;
}

export interface HitResponse {
    id: number;
    x: string;
    y: string;
    r: number;
    hitStatus: boolean;
    executionTime: number;
    timeStart: string;
}

export interface PageResponse {
    content: HitResponse[];
    totalPages: number;
    totalElements: number;
    number: number;
    size: number;
    first: boolean;
    last: boolean;
}

export interface CoordinatesRequest {
    xlist: number[];
    y: number;
    r: number;
}

export interface AuthRequest {
    login: string,
    password: string
}

export function formatHitResponse(hit: HitResponse): ResultItem {
    const date = new Date(hit.timeStart);
    const formattedDate = date.toLocaleDateString('ru-RU', {
        day: '2-digit',
        month: '2-digit',
        year: 'numeric',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
    });
    
    return {
        id: hit.id,
        x: hit.x,
        y: hit.y,
        r: hit.r,
        hit: hit.hitStatus,
        formattedTimestamp: formattedDate,
        formattedExecutionTime: `${hit.executionTime} мс`
    };
}

export interface RegisterRequest {
    login: string,
    password: string
}

export interface ResultsState {
    results: ResultItem[];
    totalPages: number,
    totalResults: number,
    loading: boolean;
    page: number,
    error: string | null;
    r: number,
}


export interface AuthState {
    loginLoading: boolean;
    registerLoading: boolean;
    loginError: string | null;
    registerError: string | null;
    registerSuccess: boolean,
    authSuccess: boolean,
    authorized: boolean
}


export type AppAction = ResultsActionType | AuthActionType;

export interface RootState {
    results: ResultsState;
    auth: AuthState;
}