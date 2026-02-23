// OpenCVApplication.cpp : Defines the entry point for the console application.
//

#include "stdafx.h"
#include "common.h"
#include <opencv2/core/utils/logger.hpp>
#include "Functions.h"
#include <queue> 
#include <algorithm>

using namespace std;
using namespace cv;

wchar_t* projectPath;

typedef struct {
    int xAxis;
    double Yscore;
    double angle;
} SymmetryAxis;

CascadeClassifier face_cascade;
CascadeClassifier nose_cascade;

double computeYScoreForAxis(const Mat& face, int x0)
{
    vector<double> diffs;
    diffs.reserve(face.rows * face.cols);

    for (int y = 0; y < face.rows; y++)
    {
        const uchar* row = face.ptr<uchar>(y);
        int xmax = min(x0, face.cols - 1 - x0);

        for (int x = 1; x < xmax; x++)
        {
            int diff = abs(face.at<uchar>(y,x0 - x) - face.at<uchar>(y, x0 + x));
            diffs.push_back(diff);
        }
    }

    if (diffs.size() < 10) 
        return 0.0;

    double mean = 0;
    for (double v : diffs) 
        mean += v;
    mean /= diffs.size();

    int mean_count = 0;
    for (double v : diffs)
        if (abs(v - mean) < 8) // +- 4
            mean_count++;

    double var = 0;
    for (double v : diffs)
        var += (v - mean) * (v - mean);
    var /= diffs.size();

    if (var < 1e-6) 
        return 0.0;

    return (double)mean_count / var;
}

SymmetryAxis findSymmetryAxis(const Mat& face, int noseX)
{
    SymmetryAxis axis{};
    axis.xAxis = 0;
    axis.Yscore = 0;

    int left, right;

    if (noseX >= 0)
    {
        left = max(0, noseX - 40);
        right = min(face.cols - 1, noseX + 40);
    }
    else
    {
        left = (int)(face.cols * 0.25);
        right = (int)(face.cols * 0.75);
    }

    for (int x = left; x <= right; x++)
    {
        double Y = computeYScoreForAxis(face, x);
        if (Y > axis.Yscore)
        {
            axis.Yscore = Y;
            axis.xAxis = x;
        }
    }

    return axis;
}

SymmetryAxis findBestOrientation(const Mat& face, Point2f nose)
{
    SymmetryAxis best{};
    best.Yscore = -1;
    best.xAxis = face.cols / 2;
    best.angle = 0;

    Point2f c(face.cols / 2.f, face.rows / 2.f);

    for (double ang = -15; ang <= 15; ang += 1.0)
    {
        Mat R = getRotationMatrix2D(c, ang, 1.0);

        Mat rotated;
        warpAffine(face, rotated, R, face.size(),
            INTER_LINEAR, BORDER_REFLECT101);

        int noseXrot = -1;
        if (nose.x >= 0)
        {
            Point2f rn;
            rn.x = R.at<double>(0, 0) * nose.x +
                R.at<double>(0, 1) * nose.y +
                R.at<double>(0, 2);
            rn.y = R.at<double>(1, 0) * nose.x +
                R.at<double>(1, 1) * nose.y +
                R.at<double>(1, 2);
            noseXrot = (int)rn.x;
        }

        SymmetryAxis ax = findSymmetryAxis(rotated, noseXrot);

        if (ax.Yscore > best.Yscore)
        {
            best = ax;
            best.angle = ang;
        }
    }

    return best;
}

void drawRotatedSymmetryAxis(Mat& img, const Rect& faceRect, double angle, int axisX, Scalar col)
{
    int H = faceRect.height;
    int W = faceRect.width; 

    Point2f p1(axisX, 0);
    Point2f p2(axisX, H);

    Point2f c(W / 2.f, H / 2.f);

    Mat R = getRotationMatrix2D(c, -angle, 1.0);

    Point2f q1, q2;
    q1.x = R.at<double>(0, 0) * p1.x + R.at<double>(0, 1) * p1.y + R.at<double>(0, 2);
    q1.y = R.at<double>(1, 0) * p1.x + R.at<double>(1, 1) * p1.y + R.at<double>(1, 2);

    q2.x = R.at<double>(0, 0) * p2.x + R.at<double>(0, 1) * p2.y + R.at<double>(0, 2);
    q2.y = R.at<double>(1, 0) * p2.x + R.at<double>(1, 1) * p2.y + R.at<double>(1, 2);

    double sx = (double)faceRect.width / W;
    double sy = (double)faceRect.height / H;

    q1.x = faceRect.x + q1.x * sx;
    q1.y = faceRect.y + q1.y * sy;
    q2.x = faceRect.x + q2.x * sx;
    q2.y = faceRect.y + q2.y * sy;

    line(img, q1, q2, col, 2, LINE_AA);
}

Point2f findBrightestNearCenter(Mat roi, Point2f center, float radius)
{
    int maxVal = -1;
    Point2f best = center;

    for (int y = 0; y < roi.rows; y++)
    {
        for (int x = 0; x < roi.cols; x++)
        {
            float dx = x - center.x;
            float dy = y - center.y;

            if (dx * dx + dy * dy > radius * radius)
                continue;

            int v = roi.at<uchar>(y, x);
            if (v > maxVal)
            {
                maxVal = v;
                best = Point2f(x, y);
            }
        }
    }
    return best;
}

Point2f findNoseWeightedCentroid(Mat roi, Point2f center, float radius)
{
    double sum = 0, sx = 0, sy = 0;

    for (int y = 0; y < roi.rows; y++)
    {
        for (int x = 0; x < roi.cols; x++)
        {
            float dx = x - center.x;
            float dy = y - center.y;
            if (dx * dx + dy * dy > radius * radius)
                continue;

            double w = roi.at<uchar>(y, x);
            sum += w;
            sx += w * x;
            sy += w * y;
        }
    }

    if (sum < 1e-6)
        return center;

    return Point2f(sx / sum, sy / sum);
}


void DetectFaceROI(const string& window_name, Mat frame, int minFaceSize, int minNoseSize)
{
    Mat gray;
    cvtColor(frame, gray, COLOR_BGR2GRAY);
    equalizeHist(gray, gray);

    vector<Rect> faces;
    face_cascade.detectMultiScale(gray, faces, 1.1, 2, 0, Size(minFaceSize, minFaceSize));
    if (faces.empty()) return;

    Rect bestface = faces[0];
    for (int i = 0; i < faces.size(); i++) {
        if (faces[i].area() > bestface.area())
            bestface = faces[i];
    }

    rectangle(frame, bestface, Scalar(0, 0, 255), 3);

    Mat faceROI = gray(bestface).clone();

    Rect nose_region(
        bestface.x,
        bestface.y + 0.4 * bestface.height,
        bestface.width,
        bestface.height * 0.35
    );

    Mat noseROI = gray(nose_region);
    vector<Rect> noses;
    nose_cascade.detectMultiScale(noseROI, noses, 1.1, 2, 0, Size(minNoseSize, minNoseSize));

    Point2f nose(-1, -1);

    if (!noses.empty())
    {
        Rect n = noses[0];
        for (int i = 0; i < noses.size(); i++) {
            if (noses[i].area() > n.area())
                n = noses[i];
        }

        rectangle(frame,Rect(nose_region.x + n.x, nose_region.y + n.y, n.width, n.height),Scalar(0, 255, 0), 2);

        Mat noseGray = noseROI(n);

        Point2f center(n.width / 2.f, n.height / 2.f);
        float radius = min(n.width, n.height) * 0.25f;
        Point2f brightestPoint = findNoseWeightedCentroid(noseGray, center, radius);
        printf("BRIGHTEST: x=%.1f, y=%.1f\n", brightestPoint.x, brightestPoint.y);

        int cx = nose_region.x + n.x + brightestPoint.x;
        int cy = nose_region.y + n.y + brightestPoint.y;

        printf("NOSE: x=%d, y=%d\n", cx, cy);

        circle(frame, Point(cx, cy), 3, Scalar(255, 0, 0), -1);

        nose.x = cx - bestface.x;
        nose.y = cy - bestface.y;
    }

    SymmetryAxis ax = findBestOrientation(faceROI, nose);

    int axisX_for_draw;

    if (nose.x >= 0)
        axisX_for_draw = (int)nose.x;
    else
        axisX_for_draw = ax.xAxis;

    drawRotatedSymmetryAxis(frame, bestface, ax.angle, axisX_for_draw, Scalar(0, 255, 0));

    printf("FINAL Angle=%.1f  Y=%.3f\n", ax.angle, ax.Yscore);

    imshow(window_name, frame);
}

int main()
{
    cv::utils::logging::setLogLevel(cv::utils::logging::LOG_LEVEL_FATAL);

    face_cascade.load("haarcascade_frontalface_alt.xml");
    nose_cascade.load("haarcascade_mcs_nose.xml");

    int minFaceSize = 30;
    int minNoseSize = 6;

    char fname[MAX_PATH];
    while (openFileDlg(fname))
    {
        Mat src = imread(fname);
        DetectFaceROI("Symmetry Axis", src, minFaceSize, minNoseSize);
        waitKey(0);
    }
    return 0;
}

