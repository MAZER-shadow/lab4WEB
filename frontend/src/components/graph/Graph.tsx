import React from 'react';
import {connect} from "react-redux";
import type {CoordinatesRequest, ResultItem, RootState} from "../../redux/types.ts";
import {getLabelsView, getPointView, getShapesView} from "./graph-handler.tsx";
import store from "../../redux/store.ts";
import {addResultThunk} from "../../redux/actions/resultsActions.ts";
import {ONE_UNIT_PX, centerY, centerX} from "./graph-handler.tsx"; 
import styles from './Graph.module.css';

interface GraphState {
    mouseX: number | null;
    mouseY: number | null;
    displayX: number | null; 
    displayY: number | null;
}

class Graph extends React.Component<any, GraphState> {

    private notificationTimer: number | null = null;

    constructor(props: any) {
        super(props);
        this.state = {
            mouseX: null,
            mouseY: null,
            displayX: null,
            displayY: null,
        };
    }
    
    componentWillUnmount() {
        if (this.notificationTimer) {
            clearTimeout(this.notificationTimer);
        }
    }

    handleSvgClick = (event: React.MouseEvent<SVGSVGElement>) => {
        const r = this.props.r;
        
        if(r <= 0) {
            this.props.setNotification("Чтобы отправить точку, пожалуйста, выберите R.");
            
            if (this.notificationTimer) {
                clearTimeout(this.notificationTimer);
            }
            
            this.notificationTimer = setTimeout(() => {
                this.props.setNotification(null);
                this.notificationTimer = null;
            }, 3000) as unknown as number; 
            
            return;
        }
        
        this.props.setNotification(null);

        const svg = event.currentTarget;
        const rect = svg.getBoundingClientRect();

        const clickX = event.clientX - rect.left;
        const clickY = event.clientY - rect.top;
        const mathX = Number(((clickX - centerX) / ONE_UNIT_PX));
        const mathY = Number(((centerY - clickY) / ONE_UNIT_PX));

        const formData: CoordinatesRequest = {
            xlist: [mathX],
            y: mathY,
            r: r
        };
        store.dispatch(addResultThunk(formData));

    }

    handleMouseMove = (event: React.MouseEvent<SVGSVGElement>) => {
        const { r } = this.props;

        if (r <= 0) {
            if (this.state.mouseX !== null) {
                this.setState({ mouseX: null, mouseY: null, displayX: null, displayY: null });
            }
            return;
        }
        
        const svg = event.currentTarget;
        const rect = svg.getBoundingClientRect();
        
        const mouseX = event.clientX - rect.left;
        const mouseY = event.clientY - rect.top;

        const mathX = (mouseX - centerX) / ONE_UNIT_PX;
        const mathY = (centerY - mouseY) / ONE_UNIT_PX;

        this.setState({
            mouseX: mouseX,
            mouseY: mouseY,
            displayX: mathX, 
            displayY: mathY, 
        });
    }

    handleMouseLeave = () => {
        this.setState({
            mouseX: null,
            mouseY: null,
            displayX: null,
            displayY: null,
        });
    }

    render() {
        const {results, r} = this.props;
        const { mouseX, mouseY, displayX, displayY } = this.state; 

        const showCrosshair = mouseX !== null
                              && mouseY !== null 
                              && displayX !== null 
                              && displayY !== null 
                              && r > 0;
        
        const svgClassName = r > 0 ? styles.activeGraph : '';

        return (
            <div className={styles.container}>
                <div className={styles.graphContainer}>
                    <h2>График</h2>
                    <div className={styles.svgContainer}>
                        <svg
                            width="350"
                            height="350"
                            viewBox="0 0 350 350"
                            xmlns="http://www.w3.org/2000/svg"
                            onClick={this.handleSvgClick}
                            onMouseMove={this.handleMouseMove}
                            onMouseLeave={this.handleMouseLeave}
                            className={svgClassName}
                        >
                            <g id="shapes" className={styles.shapesGroup}>
                                {getShapesView(r)}
                            </g>
                            <g id="labels" className={styles.labelsGroup}>
                                {/* ... метки осей ... */}
                                <text x="180" y="10">Y</text>
                                <text x="340" y="170">X</text>
                                {getLabelsView(r)}
                            </g>
                            <g id="axes" className={styles.axesGroup}>
                                <line x1="175" y1="0" x2="175" y2="350"></line>
                                <polygon points="175,0 172,8 178,8" className={styles.axisArrow}></polygon>
                                <line x1="0" y1="175" x2="350" y2="175"></line>
                                <polygon points="350,175 342,172 342,178" className={styles.axisArrow}></polygon>
                            </g>
                            <g id="history-points">
                                {results.map((result: ResultItem) => (
                                    <g key={result.id}>
                                        {getPointView(result, r)}
                                    </g>
                                ))}
                            </g>

                            {showCrosshair && (
                                <g className={styles.crosshair}>
                                    <line x1={mouseX!} y1="0" x2={mouseX!} y2="350" />
                                    <line x1="0" y1={mouseY!} x2="350" y2={mouseY!} />
                                    
                                    <text
                                        x={mouseX! + 5} 
                                        y={mouseY! - 10} 
                                        className={styles.crosshairText}
                                    >
                                        X: {displayX!.toFixed(2)}
                                    </text>

                                    <text
                                        x={mouseX! + 5} 
                                        y={mouseY! + 20} 
                                        className={styles.crosshairText}
                                    >
                                        Y: {displayY!.toFixed(2)}
                                    </text>
                                </g>
                            )}

                        </svg>
                    </div>
                </div>
            </div>
        );
    }
}

const mapStateToProps = (state: RootState) => ({
    results: state.results.results,
    r: state.results.r,
    totalPages: state.results.totalPages,
    page: state.results.totalPages
});

export default connect(mapStateToProps)(Graph);